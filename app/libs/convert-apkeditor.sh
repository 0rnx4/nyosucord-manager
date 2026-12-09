APKEDITOR_URL="https://github.com/REAndroid/APKEditor/releases/download/V1.4.9/APKEditor-1.4.9.jar"
APKEDITOR_FILE_NAME="apkeditor"

function cleanup {
  rm -rf $APKEDITOR_FILE_NAME.jar META-INF AndroidManifest.xml classes.jar R.txt
}

cleanup

curl -sSL -o $APKEDITOR_FILE_NAME.jar $APKEDITOR_URL

unzip -q $APKEDITOR_FILE_NAME.jar "META-INF/**"
mv $APKEDITOR_FILE_NAME.jar classes.jar
touch R.txt
cat >AndroidManifest.xml <<EOF
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.reandroid.apkeditor">
    <uses-sdk android:minSdkVersion="28" android:targetSdkVersion="34" />
</manifest>
EOF

rm -f $APKEDITOR_FILE_NAME.aar
zip -rq $APKEDITOR_FILE_NAME.aar R.txt AndroidManifest.xml META-INF classes.jar
cleanup

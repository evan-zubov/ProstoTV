. ./env.ps1
if(!(Test-Path libs.zip)){
 java -cp ../android-14/lib/d8.jar com.android.tools.r8.D8 --min-api 28 --lib $api --intermediate --output libs.zip $libs
}
javac -encoding UTF-8 -source 8 -target 8 -classpath "$api;lib/*" -d classes src/*.java
if($LASTEXITCODE){throw 'javac'}
$cls=(Get-ChildItem classes -Recurse -Filter *.class).FullName
java -cp ../android-14/lib/d8.jar com.android.tools.r8.D8 --min-api 28 --lib $api --output dex libs.zip $cls *> buildlog
if($LASTEXITCODE){Get-Content buildlog -First 10;throw 'dex'}
aapt.exe package -f -M AndroidManifest.xml -S res -A assets -I $api -F unsigned.apk dex
if($LASTEXITCODE){throw 'aapt'}
zipalign.exe -f 4 unsigned.apk aligned.apk
if(!$env:PROSTOTV_STOREPASS){throw "Set PROSTOTV_STOREPASS before signing"}
if(!(Test-Path sign.p12)){keytool -genkeypair -keystore sign.p12 -storepass:env PROSTOTV_STOREPASS -alias prostotv -keyalg RSA -validity 10000 -dname CN=ProstoTV}
java -jar ../android-14/lib/apksigner.jar sign --ks sign.p12 --ks-pass env:PROSTOTV_STOREPASS --out tv.apk aligned.apk
java -jar ../android-14/lib/apksigner.jar verify tv.apk
if($LASTEXITCODE){throw 'verify'}


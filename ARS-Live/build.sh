set -e
J=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf obj bin && mkdir obj bin
javac -nowarn --release 8 -cp $J -d obj java/com/ars/live/*.java
dalvik-exchange --dex --min-sdk-version=26 --output=bin/classes.dex obj
aapt package -f -M AndroidManifest.xml -I $J -A assets --min-sdk-version 26 --target-sdk-version 33 -F bin/u.apk
(cd bin && aapt add u.apk classes.dex >/dev/null)
zipalign -f 4 bin/u.apk bin/a.apk
[ -f debug.jks ] || keytool -genkeypair -keystore debug.jks -storepass android -keypass android -alias d -keyalg RSA -validity 10000 -dname CN=ARS
apksigner sign --ks debug.jks --ks-pass pass:android --out ARS-Live.apk bin/a.apk

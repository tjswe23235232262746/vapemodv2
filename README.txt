VAPE MOD for Minecraft 26.2 (Fabric)  -  build the JAR

EASIEST (no installs): GitHub builds it for you
 1. Make a free account at github.com, click New repository (any name), keep it public.
 2. Click "uploading an existing file", drag in EVERYTHING from this folder
    (src, gradle, build.gradle, gradlew, ...). If .github didn't upload:
    Add file > Create new file, type  .github/workflows/build.yml  and paste the file's contents.
 3. Open the "Actions" tab. The "build-jar" run starts by itself (~3 min).
 4. Click the finished run > Artifacts > vapemod-jar. Unzip it, use  vapemod-1.0.0.jar
    (NOT the -sources jar).

OR on your PC: install JDK 25, open a terminal here, run   ./gradlew build   (Windows: gradlew.bat build)
 The jar is in build/libs/vapemod-1.0.0.jar

INSTALL: put the jar + Fabric API (26.2) in your mods folder. Fabric Loader 0.20.1+.

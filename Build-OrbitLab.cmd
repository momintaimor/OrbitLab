@echo off
setlocal
cd /d "%~dp0"
where javac >nul 2>nul || (echo Java 17+ JDK is required on PATH to build. The prebuilt JAR only needs Java. & exit /b 1)
if not exist build\classes mkdir build\classes
(for %%I in (src\orbitlab\*.java tests\orbitlab\*.java) do @echo "%%I") > build\sources.txt
javac --release 17 -encoding UTF-8 -d build\classes @build\sources.txt || exit /b 1
java -cp build\classes orbitlab.EngineTest || exit /b 1
java -cp build\classes orbitlab.ParallelTest || exit /b 1
jar cfe OrbitLab-v2.0.jar orbitlab.Main -C build\classes orbitlab || exit /b 1
echo Built OrbitLab-v2.0.jar

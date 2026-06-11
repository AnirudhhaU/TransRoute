@REM ----------------------------------------------------------------------------
@REM Maven Wrapper startup batch script
@REM ----------------------------------------------------------------------------
@IF "%__MVNW_ARG0_NAME__%"=="" (SET __MVNW_ARG0_NAME__=%~nx0)
@SET @@ESCAPE=^
@SETLOCAL

@SET MAVEN_PROJECTBASEDIR=%~dp0
@SET MAVEN_WRAPPER_PROPERTIES=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.properties

@SET DOWNLOAD_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip

@FOR /F "usebackq tokens=1,2 delims==" %%A IN ("%MAVEN_WRAPPER_PROPERTIES%") DO (
    @IF "%%A"=="distributionUrl" SET DOWNLOAD_URL=%%B
)

@SET MAVEN_USER_HOME=%USERPROFILE%\.m2
@SET M2_HOME=%MAVEN_USER_HOME%\wrapper\dists\apache-maven-3.9.6
@SET MAVEN_HOME=%M2_HOME%

@IF EXIST "%M2_HOME%\bin\mvn.cmd" GOTO run
@IF EXIST "%M2_HOME%\bin\mvn.bat" GOTO run

@ECHO Downloading Maven 3.9.6 to %M2_HOME% ...
@ECHO This is a one-time download. Please wait...

@MKDIR "%M2_HOME%" 2>NUL

@SET DOWNLOAD_ZIP=%TEMP%\apache-maven-3.9.6-bin.zip
@powershell -Command "& { [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; (New-Object Net.WebClient).DownloadFile('%DOWNLOAD_URL%', '%DOWNLOAD_ZIP%') }"

@ECHO Extracting Maven...
@powershell -Command "& { Add-Type -AssemblyName System.IO.Compression.FileSystem; [System.IO.Compression.ZipFile]::ExtractToDirectory('%DOWNLOAD_ZIP%', '%MAVEN_USER_HOME%\wrapper\dists\') }"

@REN "%MAVEN_USER_HOME%\wrapper\dists\apache-maven-3.9.6" "apache-maven-3.9.6" 2>NUL
@DEL "%DOWNLOAD_ZIP%"

@ECHO Maven downloaded successfully!

:run
@SET MAVEN_CMD_LINE_ARGS=%*
@SET JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot
@IF EXIST "%M2_HOME%\bin\mvn.cmd" (
    "%M2_HOME%\bin\mvn.cmd" %*
) ELSE (
    @ECHO ERROR: Maven not found at %M2_HOME%\bin\mvn.cmd
    @ECHO Please delete %USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.6 and re-run.
    @EXIT /B 1
)

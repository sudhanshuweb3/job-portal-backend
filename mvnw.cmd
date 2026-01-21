@REM Maven Wrapper startup batch script
@REM
@REM Required ENV vars:
@REM JAVA_HOME - location of a JDK home dir

@echo off

set ERROR_CODE=0
set MAVEN_WRAPPER_JAR="%~dp0.mvn\wrapper\maven-wrapper.jar"
set MAVEN_PROJECTBASEDIR=%~dp0

@REM Find the project base dir
set WDIR=%MAVEN_PROJECTBASEDIR%
IF NOT "%MAVEN_PROJECTBASEDIR%"=="" goto baseDirFound
set WDIR=%CD%
:baseDirFound

if "%JAVA_HOME%" == "" goto noJavaHome
set JAVA_EXE="%JAVA_HOME%\bin\java.exe"
goto execute

:noJavaHome
set JAVA_EXE=java.exe
echo.
echo Warning: JAVA_HOME environment variable is not set.
echo.

:execute
%JAVA_EXE% -classpath %MAVEN_WRAPPER_JAR% "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" org.apache.maven.wrapper.MavenWrapperMain %*
if ERRORLEVEL 1 goto error
goto end

:error
set ERROR_CODE=1

:end
exit /B %ERROR_CODE%

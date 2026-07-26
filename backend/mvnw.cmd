@echo off
setlocal

set "BASE_DIR=%~dp0"
set "BASE_DIR=%BASE_DIR:~0,-1%"
set "WRAPPER_DIR=%BASE_DIR%\.mvn\wrapper"
set "WRAPPER_JAR=%WRAPPER_DIR%\maven-wrapper.jar"
set "MAVEN_USER_HOME=%BASE_DIR%\.mvn\maven-cache"
set "MAVEN_REPO_LOCAL=%BASE_DIR%\.mvn\repository"

if not exist "%WRAPPER_JAR%" (
  echo Maven Wrapper is missing: "%WRAPPER_JAR%"
  exit /b 1
)

java %JAVA_OPTS% -Dmaven.user.home="%MAVEN_USER_HOME%" -Dmaven.repo.local="%MAVEN_REPO_LOCAL%" -Dmaven.multiModuleProjectDirectory="%BASE_DIR%" -classpath "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*
exit /b %ERRORLEVEL%

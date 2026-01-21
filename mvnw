#!/bin/sh
# ----------------------------------------------------------------------------
# Maven Wrapper startup batch script, version 3.2.0
# ----------------------------------------------------------------------------

MAVEN_DOWNLOAD_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip"

if [ -z "$JAVA_HOME" ] ; then
  JAVACMD="java"
else
  JAVACMD="$JAVA_HOME/bin/java"
fi

exec "$JAVACMD" -classpath .mvn/wrapper/maven-wrapper.jar "-Dmaven.multiModuleProjectDirectory=$MAVEN_PROJECTBASEDIR" org.apache.maven.wrapper.MavenWrapperMain "$@"

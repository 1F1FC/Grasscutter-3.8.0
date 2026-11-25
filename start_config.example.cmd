@rem
@rem Copyright (C) 2002-2022 MlgmXyysd All Rights Reserved.
@rem

@echo off
set "CUR_PATH=%~dp0"

@rem This will not work if your java or mitmproxy is in a different location, plugin as necessary
@rem this just saves you from changing your PATH

@rem Executable Path
@rem Note: Fill DO_NOT_CHECK_PATH if you need to run it from PATH
@rem without detecting whether the executable file exists
@rem This checkout targets Java 17; JAVA17_HOME can override the local installation.
set "JAVA_PATH="
if defined JAVA_HOME set "JAVA_PATH=%JAVA_HOME%\bin\"
if defined JAVA17_HOME set "JAVA_PATH=%JAVA17_HOME%\bin\"
set MITMDUMP_PATH=%CUR_PATH%
set MONGODB_PATH=%CUR_PATH%

@rem Utility Path
set "SERVER_JAR_PATH=%CUR_PATH%"
set "DATABASE_STORAGE_PATH=%CUR_PATH%resources\Database"

@rem Utility Name
set "SERVER_JAR_NAME=grasscutter-1.6.3-game3.8.0-buff-stamina-fix-dev.jar"
set PROXY_SCRIPT_NAME=proxy

@rem Launch the server only by default. Manage MongoDB and the client proxy separately.
@rem Set either flag to true to enable the original optional daemon launcher.
set "AUTO_START_PROXY=false"
set "AUTO_START_MONGODB=false"
set "JVM_ARGS=-Dfile.encoding=UTF-8 -Xms512m -Xmx4g"
@rem Keep a double-clicked console open after an error or normal shutdown.
@rem Automated callers can set GRASSCUTTER_NO_PAUSE=1 to override this.
set "PAUSE_ON_EXIT=true"

# Flopsii
~~Your new best friend!~~ A bot for Discord.


## Introduction


## Commands


### Local configuration

Build with Java 11 or later: `mvn verify`. Copy `config.example.ini` to
`config.ini` in the working directory. Keep that file and runtime logs out of
source control. Back up any existing local configuration before updating.

Use a separate Discord application for development. Set `FLOPSII_TOKEN_DEV`
when `ProductionMode=false` or `FLOPSII_TOKEN_PROD` when it is `true`;
a token in the corresponding local INI field is supported as a fallback.
The INI uses section headers and literal `key = value` entries.
Set `Dev_ID` to the bot operator's Discord user ID. Bot-wide administrative
commands require that identity and Discord administrator permissions.

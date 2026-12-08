# Flopsii
~~Your new best friend!~~ A bot for Discord.

## Introduction

Flopsii is a Java Discord bot for server info, moderation, and a few everyday utilities. Its slash commands run in Discord servers, not in DMs. Start with `/help` for a command list tailored to your permissions, or try `/time` to check that the bot is responding.

## Commands

### General and fun

| Command | What it does |
| --- | --- |
| `/help` | Sends the command overview by DM. |
| `/avatar user:@member` | Shows a selected member's avatar. |
| `/whois user:@member` | Shows account and server membership details, including roles. |
| `/serverinfo` | Shows server details such as the owner, member count, channels, and roles. |
| `/time` | Shows the current time in nine cities, including Berlin, New York, and Tokyo. |
| `/invite` | Shows the bot's configured invite link. |
| `/random` | Picks and mentions a random non-bot member from the current server text channel. |

### Moderation

| Command | Who can use it | What it does |
| --- | --- | --- |
| `/clear value:10` | Server administrators | Deletes recent messages in the current server text channel. Accepts 2–99. Flopsii needs **Read Message History** and **Manage Messages** in that channel. |

### Bot administration

These commands require both the Discord user ID configured as `Dev_ID` and administrator permissions in the server.

| Command | What it does |
| --- | --- |
| `/activity value:Testing` | Changes the bot's displayed activity across servers. |
| `/onlinestatus value:idle` | Changes the bot's online status. Values: `online`, `idle`, `dnd`, `invisible`. |
| `/debug` | Shows ping and uptime. Runs only in development mode. |
| `/shutdown` | Stops the running bot process. |

## Run locally

You'll need a JDK (Java 11 or later), Maven, and a Discord bot application installed in a test server.

1. Copy [`config.example.ini`](config.example.ini) to `config.ini` in the repository root. Back up any existing local configuration before updating.
2. Keep `ProductionMode=false` for development and use a separate Discord application from production. Set `FLOPSII_TOKEN_DEV` in the bot process's environment. With `ProductionMode=true`, the bot reads `FLOPSII_TOKEN_PROD` instead. A token in the corresponding local INI field (`Token_Dev` or `Token_Prod`) is also supported. Never commit `config.ini`, tokens, or runtime logs.
3. Set `Dev_ID` to your Discord user ID if you need the bot administration commands. Set `Invite_Link` if you want `/invite` to return a working link.
4. Build and start from the repository root:

   ```sh
   mvn clean verify
   mvn dependency:copy-dependencies -DincludeScope=runtime
   java -cp 'target/classes:target/dependency/*' net.flopzey.bot.core.Main
   ```

   On Windows, use `;` instead of `:` between the two classpath entries.

Flopsii registers slash commands for the application whose token it uses. After startup, try `/time` on your test server. If commands don't appear, check that the bot is online, that the correct application is installed in that server, and that your channel allows application commands. If `/help` doesn't reach you, check whether you allow DMs from the server.

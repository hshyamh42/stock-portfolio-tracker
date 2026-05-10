#!/bin/bash

# Check if the value for TOTP is provided
if [ -z "$1" ]; then
    echo "Usage: $0 <TOTP_VALUE>"
    exit 1
fi

# Define the environment variable and its value from the argument
VAR_NAME="TOTP"
VAR_VALUE="$1"

# Specify the profile file to be modified
PROFILE_FILE="$HOME/.zprofile"

# Create a backup of .zprofile
cp "$PROFILE_FILE" "$PROFILE_FILE.backup"

# Check if the variable is already set in .zprofile
if grep -q "^export $VAR_NAME=" "$PROFILE_FILE"; then
    # If the variable exists, replace its value
    sed -i.bak "s|^export $VAR_NAME=.*|export $VAR_NAME=\"$VAR_VALUE\"|" "$PROFILE_FILE"
    echo "$VAR_NAME value replaced with $VAR_VALUE in $PROFILE_FILE"
else
    # If the variable does not exist, append it to .zprofile
    echo "export $VAR_NAME=\"$VAR_VALUE\"" >> "$PROFILE_FILE"
    echo "$VAR_NAME set to $VAR_VALUE in $PROFILE_FILE"
fi

# Optional: Reload the .zprofile file to apply the changes in the current session
source "$PROFILE_FILE"
source /Users/syam.elakapalli/.zprofile

echo "Reloaded $PROFILE_FILE"


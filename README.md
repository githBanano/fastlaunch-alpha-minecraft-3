# Contronect

Contronect is an Android phone remote for Android TV / Google TV. It uses the local Android TV Remote v2 protocol with TLS pairing, persistent low-latency sessions, mDNS discovery, manual IP fallback, text input, directional/media keys, touchpad navigation, voice input and app deep-link shortcuts supported by the TV.

## Connection choices
On every launch the app asks the user to choose Wi-Fi discovery, manual IP, or Ethernet. Ethernet is the same local IP transport over a supported USB-C Ethernet adapter; the TV and phone must share the LAN. A plain USB cable is not a universal remote-control connection.

## Build
GitHub Actions builds and tests the Android project. Open Actions → Contronect Android build → latest successful run → Artifacts → Contronect-Android-APK.

## Technical limits
Android TV Remote v2 does not expose a universal API to enumerate every installed package. Shortcuts/deep links depend on apps installed on the TV. Arbitrary touch injection into third-party games is not part of this protocol and cannot be guaranteed from a phone-only APK. The touchpad controls focus/navigation, not raw touch coordinates inside games.

## Source and attribution
The full Android TV Remote v2 implementation is included as a Git submodule from https://github.com/theharisshah/androidremote. The project README and upstream history contain its detailed protocol notes and notices. This repository contains the Contronect branding/build integration and connection-method chooser.

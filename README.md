# Venkat Vision

Venkat Vision is an Android Chrome-focused adaptation of the SK Vision browser mixed-reality project.

## Features
- Live rear-camera passthrough
- MediaPipe hand tracking
- Floating YouTube / web panels
- Touch controls as a fallback when hand tracking is unavailable
- Optional motion and weather features

## Run
Open the site over **HTTPS** in the latest Android Chrome browser. Camera access will not work from an ordinary insecure HTTP page. Tap **Start** and grant camera permission. Motion/location features are optional and depend on device/browser permissions.

For local testing, use a local HTTPS server or `localhost`. GitHub Pages can host this static site once Pages is enabled for the repository.

## Source and attribution
Adapted from **SK Vision** by Sudhakaran_roni:
https://github.com/Sudhakaran7/SK-Vision

The original MIT license and copyright notice are retained in `LICENSE`. This adaptation changes the branding and browser guidance; Android Chrome compatibility still needs testing on the target phone and may vary by device and embedded website restrictions.

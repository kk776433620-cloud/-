# مدينة المستغفرين — City of Istighfar

Android 3D life-simulation game project built with Java, LibGDX and OpenGL ES.

## Build
GitHub Actions builds an Android release APK on every push to main and on manual workflow dispatch.
The APK is attached to the workflow run as the artifact **City-of-Istighfar-Android**.

## Current implemented game systems
- Third-person 3D town scene with roads, plaza, buildings, trees and NPC residents.
- Touch movement and follow camera.
- Istighfar progression, levels, coins, work, energy, market and building interactions.
- Local save data for progression and currency.

This is an actively buildable foundation. Advanced systems such as persistent online multiplayer, large streamed terrain, full NPC schedules, police investigation simulation, and production backend services are not implemented in this repository yet.

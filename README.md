# BedrockCracker
___
Tool for manipulating world level RNG in order to force End Pillar generation position, helping with Bedrock item obtention in Minecraft.  
Version range: 1.5-1.8

``` mermaid
---
title: Bedrock Cracker
---

flowchart LR

subgraph App.java
    main
end

subgraph GUI
    main ==>show
    show --> createInfoPanel
    show --> createVersionPanel
    show --> createSetupPanel
    show --> createCrackerPanel
    
    subgraph Events
        versionSelect
        crackSpikeButton
        crackHopperButton
        clear
    end
    
end

subgraph SeedCracker
    crackHopperButton --> crackHopper --> crackSeed
    findSeed[findClosestSeed] --> findAdvances
end

subgraph SpikeCracker
    crackSpikeButton --> simulate
end

subgraph TickCracker
    simulate --> crackSpike
end

createVersionPanel --> versionSelect
createSetupPanel --> crackSpikeButton
createCrackerPanel --> crackHopperButton
createCrackerPanel & createSetupPanel --> clear
simulate --o|curernt seed| crackSeed
crackSeed --> findSeed
crackSpike --> findSeed
versionSelect ~~~ simulate
simulate --o versionSelect

```

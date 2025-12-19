# BedrockCracker
___
Universal seed cracker for obtaining the bedrock item in Minecraft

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
        createVersionPanel --> versionSelect
        createSetupPanel --> crackSpikeButton
        createCrackerPanel --> crackHopperButton
        createCrackerPanel & createSetupPanel --> clear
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

simulate --o|curernt seed| crackSeed
crackSeed --> findSeed
crackSpike --> findSeed
versionSelect ~~~ simulate
simulate --o versionSelect

```

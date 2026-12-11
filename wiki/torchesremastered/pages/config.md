# Server Configuration (`config/torchesremastered.json`)

```json
{
  "maxTickMultiplier": 8,
  "accelerateBlockEntities": true,
  "accelerateRandomTicks": true,
  "tickBlockBlacklist": [
    "torchesremastered:tick_torch",
    "torchesremastered:wall_tick_torch",
    "minecraft:bedrock",
    "minecraft:command_block",
    "minecraft:repeating_command_block",
    "minecraft:chain_command_block"
  ]
}
```

- `maxTickMultiplier`: Maximum allowed Chrono Torch multiplier (`2`–`16`, default `8`).
- `accelerateBlockEntities`: Enable/disable extra `BlockEntityTicker` ticks.
- `accelerateRandomTicks`: Enable/disable extra `randomTick` calls on crops, saplings, etc.
- `tickBlockBlacklist`: Block IDs skipped by the Chrono Torch.

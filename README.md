# AE2 Filters

AE2 Filters adds two configurable upgrade cards to Applied Energistics 2. Use a List Filter Card to pick specific items or fluids, or use an Attribute Filter Card to match properties such as tags, recipe inputs, and item IDs.

## List Filter Card

![List Filter Card configured with iron and gold ingots](docs/screenshots/list-filter.png)

### Options

- **Allow listed** limits the filter to its listed entries. **Deny listed** excludes those entries.
- **Ignore item data** matches by item type. Damage, enchantments, and custom names can differ.
- **Match item data** requires the same item type and matching data components, including damage, enchantments, and custom names.

## Attribute Filter Card

![Attribute Filter Card configured with a raw materials tag pattern](docs/screenshots/attribute-filter.png)

![Attribute Filter Card showing suggested attributes for diamond ore in the sample slot](docs/screenshots/attribute-filter-diamond-ore.png)

### Options

- **Deny if any attribute matches**
- **Allow if any attribute matches**
- **Allow if all attributes match**

### Pattern matching examples

| Pattern | Matches |
| --- | --- |
| `*_ore` | Item or fluid IDs ending in `_ore` |
| `#c:raw_materials/*` | Tags under `c:raw_materials/` |
| `@minecraft` | Items or fluids from the `minecraft` namespace |
| `/minecraft:.*_(ore\|log)/` | IDs matching the regular expression between slashes |

When you install several cards, allow rules add to the device's configured filter and deny rules remove matches.

## Credits

Shoutout to the Create mod team. Create's filter items inspired me to make configurable filter cards for Applied Energistics 2.

## License

[MIT](LICENSE.txt)

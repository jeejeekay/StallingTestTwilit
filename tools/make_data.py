"""Block states, models, loot, recipes, tags, world generation, advancements, English. Run: python3 tools/make_data.py"""
import json, os
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../src/main/resources'); M = 'forlornfossil'
A, D = f'{R}/assets/{M}', f'{R}/data/{M}'


def put(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', newline='\n') as f: f.write(json.dumps(obj, indent=2, ensure_ascii=False) + '\n')


T = lambda n: f'{M}:block/{n}'
PLAIN = ['hollowstone', 'hollowstone_bricks', 'cracked_hollowstone_bricks', 'chiseled_hollowstone', 'bone_dust']
ALL = PLAIN + ['gear_rail', 'cog_lamp', 'bone_gate', 'winding_altar', 'cooled_slag', 'regolith', 'crater_rock', 'star_crystal', 'cairn']
for b in PLAIN + ['cooled_slag', 'regolith', 'crater_rock', 'star_crystal']:
    put(f'{A}/models/block/{b}.json', {'parent': 'block/cube_all', 'textures': {'all': T(b)}})
    put(f'{A}/blockstates/{b}.json', {'variants': {'': {'model': T(b)} if b not in ('bone_dust', 'regolith') else [{'model': T(b), 'y': y} for y in (0, 90, 180, 270)]}})

# cairn: four stones, each a little askew on the one below
for n in ('cairn', 'cairn_ember'):
    put(f'{A}/models/block/{n}.json', {'parent': 'block/block', 'textures': {'particle': T('cairn'), 'all': T(n)}, 'elements': [
        {'from': a, 'to': b, **({'rotation': {'origin': [8, 0, 8], 'axis': 'y', 'angle': r}} if r else {}), 'faces': {d: {'texture': '#all'} for d in ('north', 'south', 'east', 'west', 'up', 'down')}}
        for a, b, r in (([2, 0, 2], [14, 6, 14], 0), ([3, 6, 4], [13, 10, 12], 22.5), ([5, 10, 4], [12, 13, 11], -22.5), ([6, 13, 6], [10, 16, 10], 0))]})
put(f'{A}/blockstates/cairn.json', {'variants': {'ember=false': {'model': T('cairn')}, 'ember=true': {'model': T('cairn_ember')}}})

# gear rail: brass lips top and bottom, a dark channel, four teeth a side
def el(a, b, faces): return {'from': a, 'to': b, 'faces': faces}
def f(tex, uv=None, cull=None): return {k: v for k, v in (('uv', uv), ('texture', tex), ('cullface', cull)) if v is not None}
E = []
for y0, y1, v0 in ((0, 3, 13), (13, 16, 0)):
    s = {d: f('#side', [0, v0, 16, v0 + 3], d) for d in ('north', 'south', 'east', 'west')}
    E.append(el([0, y0, 0], [16, y1, 16], {**s, 'up': f('#end', cull='up' if y1 == 16 else None), 'down': f('#end', cull='down' if y0 == 0 else None)}))
E.append(el([2, 3, 2], [14, 13, 14], {d: f('#channel', [2, 3, 14, 13]) for d in ('north', 'south', 'east', 'west')}))
for o in (1, 5, 9, 13):
    for d, a, b in (('north', [o, 3, 0], [o+2, 13, 2]), ('south', [o, 3, 14], [o+2, 13, 16]), ('west', [0, 3, o], [2, 13, o+2]), ('east', [14, 3, o], [16, 13, o+2])):
        side = ('east', 'west') if d in ('north', 'south') else ('north', 'south')
        E.append(el(a, b, {d: f('#tooth', [o, 3, o+2, 13], d), **{q: f('#tooth', [o + 1, 3, o + 3, 13]) for q in side}}))
put(f'{A}/models/block/gear_rail.json', {'parent': 'block/block', 'textures': {'particle': T('gear_rail_top'), 'side': T('gear_rail_side'), 'end': T('gear_rail_top'), 'channel': T('gear_rail_channel'), 'tooth': T('gear_rail_tooth')}, 'elements': E})
put(f'{A}/blockstates/gear_rail.json', {'variants': {'': {'model': T('gear_rail')}}})
for n in ('cog_lamp', 'cog_lamp_lit'): put(f'{A}/models/block/{n}.json', {'parent': 'block/cube_all', 'textures': {'all': T(n)}})
put(f'{A}/blockstates/cog_lamp.json', {'variants': {'lit=false': {'model': T('cog_lamp')}, 'lit=true': {'model': T('cog_lamp_lit')}}})
put(f'{A}/models/block/bone_gate.json', {'parent': 'block/cube_all', 'render_type': 'minecraft:cutout', 'textures': {'all': T('bone_gate')}})
put(f'{A}/models/block/bone_gate_open.json', {'parent': 'block/block', 'render_type': 'minecraft:cutout', 'textures': {'particle': T('bone_gate'), 'all': T('bone_gate')},
    'elements': [el([x, 14, 6], [x + 3, 16, 9], {d: f('#all', [1, 0, 4, 2]) for d in ('north', 'south', 'east', 'west', 'down')}) for x in (1, 6, 11)]})
put(f'{A}/blockstates/bone_gate.json', {'variants': {'open=false': {'model': T('bone_gate')}, 'open=true': {'model': T('bone_gate_open')}}})
put(f'{A}/models/block/winding_altar.json', {'parent': 'block/cube_bottom_top', 'textures': {'top': T('winding_altar_top'), 'side': T('winding_altar_side'), 'bottom': T('hollowstone_bricks')}})
put(f'{A}/blockstates/winding_altar.json', {'variants': {'': {'model': T('winding_altar')}}})
for b in ALL: put(f'{A}/models/item/{b}.json', {'parent': T(b)})
for i in ('gear_top', 'winding_key', 'clatter_gear', 'hollow_heart', 'mask_fragment', 'weld_lens', 'lodestar_sting'): put(f'{A}/models/item/{i}.json', {'parent': 'item/generated', 'textures': {'layer0': f'{M}:item/{i}'}})
put(f'{A}/models/item/stone_fang.json', {'parent': 'item/handheld', 'textures': {'layer0': f'{M}:item/stone_fang'}})
for i in ('forlorn_fossil', 'shardling', 'smeltcoil', 'cratersting', 'star_mite', 'cairnfang', 'cairnling'): put(f'{A}/models/item/{i}_spawn_egg.json', {'parent': 'item/template_spawn_egg'})

put(f'{A}/lang/en_us.json', {
    'itemGroup.forlornfossil': 'Forlorn Fossil',
    **{f'block.{M}.{b}': n for b, n in zip(ALL, ('Hollowstone', 'Hollowstone Bricks', 'Cracked Hollowstone Bricks', 'Chiseled Hollowstone', 'Bone Dust', 'Gear Rail', 'Cog Lamp', 'Bone Gate', 'Winding Altar', 'Cooled Slag', 'Regolith', 'Crater Rock', 'Star Crystal', 'Cairn'))},
    f'item.{M}.gear_top': 'Gear Top', f'item.{M}.winding_key': 'Winding Key', f'item.{M}.clatter_gear': 'Clatter Gear', f'item.{M}.hollow_heart': 'Hollow Heart', f'item.{M}.mask_fragment': 'Mask Fragment',
    f'item.{M}.forlorn_fossil_spawn_egg': 'Forlorn Fossil Spawn Egg', f'item.{M}.shardling_spawn_egg': 'Shardling Spawn Egg',
    f'item.{M}.gear_top.tip1': 'Steer into a gear rail to lock on', f'item.{M}.gear_top.tip2': 'Jump: dash, or leap off a rail', f'item.{M}.gear_top.tip3': 'The faster it goes, the harder it hits',
    f'item.{M}.clatter_gear.tip': 'Throw it: rattles where it lands. Blind things listen',
    f'item.{M}.hollow_heart.tip': 'In the off hand: a faster Gear Top',
    f'entity.{M}.gear_top': 'Gear Top', f'entity.{M}.forlorn_fossil': 'Forlorn Fossil', f'entity.{M}.shardling': 'Shardling', f'entity.{M}.clatter_gear': 'Clatter Gear',
    f'message.{M}.gear_top': 'Jump to dash or leap · look up or down to take a ramp · sneak to get off',
    f'message.{M}.altar': 'Something is missing. The keyhole is worn smooth', f'message.{M}.peaceful': 'It will not wake in a peaceful world',
    f'item.{M}.weld_lens': 'Weld Lens', f'item.{M}.smeltcoil_spawn_egg': 'Smeltcoil Spawn Egg', f'entity.{M}.smeltcoil': 'Smeltcoil', f'entity.{M}.slag_glob': 'Slag',
    f'item.{M}.lodestar_sting': 'Lodestar Sting', f'item.{M}.cratersting_spawn_egg': 'Cratersting Spawn Egg', f'item.{M}.star_mite_spawn_egg': 'Star Mite Spawn Egg', f'entity.{M}.cratersting': 'Cratersting', f'entity.{M}.star_mite': 'Star Mite',
    f'entity.{M}.star_spike': 'Star Spike', f'entity.{M}.star_seed': 'Fallen Star', f'biome.{M}.still_crater': 'Still Crater', f'command.{M}.arena_cratersting': 'Built the Still Crater (%s blocks). That is not a boulder in the middle',
    f'item.{M}.stone_fang': 'Stone Fang', f'item.{M}.stone_fang.tip': 'Use it on the ground: a row of stone teeth', f'item.{M}.cairnfang_spawn_egg': 'Cairnfang Spawn Egg', f'item.{M}.cairnling_spawn_egg': 'Cairnling Spawn Egg',
    f'entity.{M}.cairnfang': 'Cairnfang', f'entity.{M}.cairnling': 'Cairnling', f'entity.{M}.stone_tooth': 'Stone Tooth', f'entity.{M}.thrown_fang': 'Thrown Fang',
    f'biome.{M}.cairn_den': 'Cairn Den', f'command.{M}.arena_cairnfang': 'Built the Cairn Den (%s blocks). Count the wolves in that heap',
    f'biome.{M}.cinder_shelf': 'Cinder Shelf', f'command.{M}.arena_smeltcoil': 'Built the Cinder Shelf (%s blocks). Something sleeps under the middle of it',
    f'command.{M}.arena': 'Built the Hollow Gearworks (%s blocks)',
    **{f'advancements.{M}.{k}.{w}': v for k, t, d in (('root', 'Forlorn Fossil', 'Make or find a Gear Top'), ('wake', 'Wound Up', 'Turn the Winding Key and wake the Forlorn Fossil'),
        ('smelt', 'Gone Cold', 'Break up the Smeltcoil'), ('crater', 'Not a Leg to Stand On', 'Bring down the Cratersting'), ('cairn', 'Stripped to the Bone', 'Bring down Cairnfang'), ('win', 'Laid to Rest', 'Crack the mask, topple the wheel and still the heart')) for w, v in (('title', t), ('description', d))}})

# loot
def drop(item, n=None, extra=None):
    e = {'type': 'minecraft:item', 'name': item}
    if n: e['functions'] = [{'function': 'minecraft:set_count', 'count': n if isinstance(n, int) else {'type': 'minecraft:uniform', 'min': n[0], 'max': n[1]}}] + (extra or [])
    return {'rolls': 1, 'entries': [e]}
for b in ALL: put(f'{D}/loot_tables/blocks/{b}.json', {'type': 'minecraft:block', 'pools': [{**drop(f'{M}:{b}'), 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
loot = [{'function': 'minecraft:looting_enchant', 'count': {'min': 0, 'max': 1}}]
put(f'{D}/loot_tables/entities/shardling.json', {'type': 'minecraft:entity', 'pools': [drop('minecraft:bone', (0, 2), loot)]})
put(f'{D}/loot_tables/entities/forlorn_fossil.json', {'type': 'minecraft:entity', 'pools': [drop(f'{M}:hollow_heart'), drop(f'{M}:mask_fragment', (5, 9)), drop(f'{M}:gear_rail', (12, 24)), drop('minecraft:bone_block', (6, 12))]})

put(f'{D}/loot_tables/entities/smeltcoil.json', {'type': 'minecraft:entity', 'pools': [drop(f'{M}:weld_lens'), drop(f'{M}:cooled_slag', (16, 32)), drop('minecraft:iron_ingot', (12, 24)), drop('minecraft:copper_ingot', (12, 24))]})
put(f'{D}/loot_tables/entities/cratersting.json', {'type': 'minecraft:entity', 'pools': [drop(f'{M}:lodestar_sting'), drop(f'{M}:star_crystal', (10, 18)), drop('minecraft:amethyst_shard', (16, 32)), drop('minecraft:diamond', (2, 5))]})
put(f'{D}/loot_tables/entities/star_mite.json', {'type': 'minecraft:entity', 'pools': [drop('minecraft:amethyst_shard', (0, 1), loot)]})
put(f'{D}/loot_tables/entities/cairnfang.json', {'type': 'minecraft:entity', 'pools': [drop(f'{M}:stone_fang'), drop(f'{M}:cairn', (4, 8)), drop('minecraft:bone_block', (8, 14)), drop('minecraft:wither_rose', (1, 3)), drop('minecraft:diamond', (2, 5))]})
put(f'{D}/loot_tables/entities/cairnling.json', {'type': 'minecraft:entity', 'pools': [drop('minecraft:bone', (0, 1), loot)]})

# recipes
def shaped(name, rows, key, n=1): put(f'{D}/recipes/{name}.json', {'type': 'minecraft:crafting_shaped', 'pattern': rows, 'key': {k: ({'tag': v[1:]} if v[0] == '#' else {'item': v}) for k, v in key.items()}, 'result': {'item': f'{M}:{name}', 'count': n}})
C, I, G = '#forge:ingots/copper', '#forge:ingots/iron', '#forge:nuggets/gold'
shaped('gear_rail', ['CGC', 'ICI', 'CGC'], {'C': C, 'G': G, 'I': I}, 8)
shaped('gear_top', ['GRG', 'RSR', ' I '], {'G': '#forge:ingots/gold', 'R': f'{M}:gear_rail', 'S': '#minecraft:wooden_slabs', 'I': I})
shaped('winding_key', ['GCG', ' C ', ' BG'], {'G': '#forge:ingots/gold', 'C': C, 'B': '#forge:bones'})
shaped('clatter_gear', [' N ', 'NIN', ' N '], {'N': '#forge:nuggets/iron', 'I': C}, 4)
shaped('cog_lamp', [' C ', 'CGC', ' C '], {'C': C, 'G': 'minecraft:glowstone'}, 2)
shaped('hollowstone_bricks', ['SS', 'SS'], {'S': f'{M}:hollowstone'}, 4)
shaped('chiseled_hollowstone', ['SS', 'SS'], {'S': f'{M}:hollowstone_bricks'}, 4)
put(f'{D}/recipes/hollowstone.json', {'type': 'minecraft:crafting_shapeless', 'ingredients': [{'item': 'minecraft:cobbled_deepslate'}, {'item': 'minecraft:mud'}], 'result': {'item': f'{M}:hollowstone', 'count': 2}})
put(f'{D}/recipes/bone_dust.json', {'type': 'minecraft:crafting_shapeless', 'ingredients': [{'item': 'minecraft:bone_block'}, {'tag': 'minecraft:sand'}, {'tag': 'minecraft:sand'}], 'result': {'item': f'{M}:bone_dust', 'count': 4}})
put(f'{D}/recipes/cracked_hollowstone_bricks.json', {'type': 'minecraft:smelting', 'ingredient': {'item': f'{M}:hollowstone_bricks'}, 'result': f'{M}:cracked_hollowstone_bricks', 'experience': 0.1, 'cookingtime': 200})

# tags
tag = lambda p, v: put(f'{R}/data/{p}.json', {'replace': False, 'values': v})
tag(f'{M}/tags/blocks/gear_rails', [f'{M}:gear_rail'])
tag(f'{M}/tags/blocks/smeltcoil_breaks', ['minecraft:basalt', 'minecraft:smooth_basalt', 'minecraft:polished_basalt', 'minecraft:blackstone', 'minecraft:magma_block', f'{M}:cooled_slag'])
tag(f'{M}/tags/blocks/cairnfang_breaks', ['minecraft:cobblestone', 'minecraft:mossy_cobblestone', f'{M}:cairn'])
tag(f'{M}/tags/entity_types/fossil_minions', [f'{M}:shardling'])
tag(f'{M}/tags/worldgen/biome/has_structure/hollow_gearworks', ['#minecraft:is_overworld'])
tag('minecraft/tags/blocks/mineable/pickaxe', [f'{M}:{b}' for b in ALL if b not in ('bone_dust', 'regolith')])
tag('minecraft/tags/blocks/mineable/shovel', [f'{M}:bone_dust', f'{M}:regolith'])
tag('minecraft/tags/entity_types/fall_damage_immune', [f'{M}:gear_top'])

# world generation
put(f'{D}/worldgen/structure/hollow_gearworks.json', {'type': f'{M}:gearworks', 'biomes': f'#{M}:has_structure/hollow_gearworks', 'step': 'underground_structures', 'spawn_overrides': {}, 'terrain_adaptation': 'none'})
put(f'{D}/worldgen/structure_set/hollow_gearworks.json', {'structures': [{'structure': f'{M}:hollow_gearworks', 'weight': 1}], 'placement': {'type': 'minecraft:random_spread', 'spacing': 36, 'separation': 14, 'salt': 734120951}})

# the Smeltcoil's own biome: ash in hot, dim, red-brown air. Placed by its arena; nothing generates it by itself yet
put(f'{D}/worldgen/biome/cinder_shelf.json', {'has_precipitation': False, 'temperature': 2.0, 'downfall': 0.0,
    'effects': {'sky_color': 0x5A3A34, 'fog_color': 0x4A2C26, 'water_color': 0x4C6559, 'water_fog_color': 0x1A1410, 'foliage_color': 0x6B5A3C, 'grass_color': 0x6B5A3C,
                'particle': {'options': {'type': 'minecraft:ash'}, 'probability': 0.045}, 'ambient_sound': 'minecraft:ambient.basalt_deltas.loop'},
    'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': []})
put(f'{A}/particles/streak.json', {'textures': [f'{M}:streak']})
put(f'{A}/particles/star_streak.json', {'textures': [f'{M}:streak']})
# the Cratersting's: no air to speak of, a black sky over pale ground. Placed by its arena only
put(f'{D}/worldgen/biome/still_crater.json', {'has_precipitation': False, 'temperature': 0.0, 'downfall': 0.0,
    'effects': {'sky_color': 0x05050C, 'fog_color': 0x0C0B18, 'water_color': 0x4B4E86, 'water_fog_color': 0x0C0B18, 'foliage_color': 0x7F7F92, 'grass_color': 0x7F7F92,
                'particle': {'options': {'type': 'minecraft:white_ash'}, 'probability': 0.004}, 'mood_sound': {'sound': 'minecraft:ambient.cave', 'tick_delay': 6000, 'block_search_extent': 8, 'offset': 2.0}},
    'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': []})

put(f'{A}/particles/soul_streak.json', {'textures': [f'{M}:streak']})
# Cairnfang's: still, cold, blue-green dusk under rock. Placed by its den only
put(f'{D}/worldgen/biome/cairn_den.json', {'has_precipitation': False, 'temperature': 0.3, 'downfall': 0.2,
    'effects': {'sky_color': 0x24363C, 'fog_color': 0x16262B, 'water_color': 0x2E5A5C, 'water_fog_color': 0x0A1719, 'foliage_color': 0x4E6152, 'grass_color': 0x4E6152,
                'particle': {'options': {'type': 'minecraft:ash'}, 'probability': 0.008}, 'ambient_sound': 'minecraft:ambient.soul_sand_valley.loop'},
    'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': []})

# advancements
def adv(name, icon, crit, parent=None, frame='task'):
    d = {'icon': {'item': icon}, 'title': {'translate': f'advancements.{M}.{name}.title'}, 'description': {'translate': f'advancements.{M}.{name}.description'}, 'frame': frame}
    if not parent: d['background'] = f'{M}:textures/block/hollowstone_bricks.png'
    put(f'{D}/advancements/{name}.json', {**({'parent': f'{M}:{parent}'} if parent else {}), 'display': d, 'criteria': {'done': crit}})
adv('root', f'{M}:gear_top', {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': [f'{M}:gear_top']}]}})
adv('wake', f'{M}:winding_key', {'trigger': 'minecraft:impossible'}, 'root')    # given by the altar
adv('win', f'{M}:hollow_heart', {'trigger': 'minecraft:player_killed_entity', 'conditions': {'entity': {'type': f'{M}:forlorn_fossil'}}}, 'wake', 'challenge')
adv('crater', f'{M}:lodestar_sting', {'trigger': 'minecraft:player_killed_entity', 'conditions': {'entity': {'type': f'{M}:cratersting'}}}, 'root', 'challenge')
adv('cairn', f'{M}:stone_fang', {'trigger': 'minecraft:player_killed_entity', 'conditions': {'entity': {'type': f'{M}:cairnfang'}}}, 'root', 'challenge')
adv('smelt', f'{M}:weld_lens', {'trigger': 'minecraft:player_killed_entity', 'conditions': {'entity': {'type': f'{M}:smeltcoil'}}}, 'root', 'challenge')
put(f'{R}/pack.mcmeta', {'pack': {'description': 'Forlorn Fossil', 'pack_format': 15}})

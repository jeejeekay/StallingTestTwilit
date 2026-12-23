"""Block states, models, loot, recipes, tags, world generation, advancements, English. Run: python3 tools/make_data.py"""
import json, os, shutil
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../src/main/resources'); M = 'forlornfossil'
A, D = f'{R}/assets/{M}', f'{R}/data/{M}'
for d in (f'{A}/blockstates', f'{A}/models', f'{A}/particles', f'{A}/lang', f'{R}/data'): shutil.rmtree(d, ignore_errors=True)     # nothing in there is made by hand


def put(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', newline='\n') as f: f.write(json.dumps(obj, indent=2, ensure_ascii=False) + '\n')


T = lambda n: f'{M}:block/{n}'
ENGLISH = {'itemGroup.forlornfossil': 'Forlorn Fossil'}
def el(a, b, faces): return {'from': a, 'to': b, 'faces': faces}
def f(tex, uv=None, cull=None): return {k: v for k, v in (('uv', uv), ('texture', tex), ('cullface', cull)) if v is not None}
SIDES = ('north', 'south', 'east', 'west', 'up', 'down')

# ------------------------------------------------------------------ the later bosses, one line each
# name: English, trophy (item, English, what it does), other drops, arena, biome id, English, what the command says, its air, where it generates, advancement (title, text)
def air(sky, fog, water, deep, leaf, dust, much, sound=None, t=0.5, rain=False):
    return {'has_precipitation': rain, 'temperature': t, 'downfall': 0.0, 'effects': {'sky_color': sky, 'fog_color': fog, 'water_color': water, 'water_fog_color': deep, 'foliage_color': leaf, 'grass_color': leaf,
            **({'particle': {'options': {'type': f'minecraft:{dust}'}, 'probability': much}} if dust else {}),
            **({'ambient_sound': f'minecraft:{sound}'} if sound else {'mood_sound': {'sound': 'minecraft:ambient.cave', 'tick_delay': 6000, 'block_search_extent': 8, 'offset': 2.0}})}, 'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': []}
def lies(where, depth, biomes, spacing, salt, tunnel=False): return dict(where=where, depth=depth, biomes=biomes, tunnel=tunnel, spacing=spacing, separation=max(4, spacing * 2 // 5), salt=salt)
BESTIARY = {
    'hoodoo_strider': ('Hoodoo Strider', ('stilt_drum', 'Stilt Drum', 'Stand on it: a stack of rock throws you high up'), [('minecraft:red_sandstone', (12, 24)), ('minecraft:feather', (6, 12))],
        'canyon', 'stilt_canyon', 'Stilt Canyon', 'One of those rocks has feathers', air(0xD89A6A, 0xC98A5C, 0x8A5A3C, 0x3A2014, 0xB07A48, 'white_ash', 0.004, None, 1.4),
        lies('ground', 0, ['?ad_astra:martian_canyon_creek', '?ad_astra:martian_wastelands'], 30, 330912774), ('Cut Down to Size', 'Fell the Hoodoo Strider, one leg at a time')),
    'selenmoth': ('Selenmoth', ('moonlit_antenna', 'Moonlit Antenna', 'Five motes of moonlight find whoever you look at'), [(f'{M}:moth_lamp', (3, 6)), ('minecraft:white_wool', (8, 16)), ('minecraft:amethyst_shard', (8, 16))],
        'garden', 'lamp_garden', 'Lamp Garden', 'Eight lamps, all out. Light one', air(0x05050C, 0x0B0C1C, 0x4B4E86, 0x0C0B18, 0x8A8AB0, 'white_ash', 0.006, None, 0.0),
        lies('ground', 0, ['?ad_astra:lunar_wastelands'], 28, 118273645), ('Like a Moth', 'Put out the light under the Selenmoth, and then the Selenmoth')),
    'perigee': ('Perigee', ('downlink', 'Downlink', 'Marks a place; something in orbit answers'), [('minecraft:gold_ingot', (12, 24)), ('minecraft:lapis_lazuli', (12, 24)), ('minecraft:iron_ingot', (12, 24))],
        'wreckfield', 'low_orbit', 'Low Orbit', 'Do not look down', air(0x000004, 0x04040C, 0x2A3A6A, 0x04040C, 0x7F7F92, None, 0, None, 0.0),
        lies('sky', 100, ['?ad_astra:orbit'], 24, 640028813), ('Burned Up', 'Bring Perigee out of its orbit')),
    'gustwright': ('Gustwright', ('weavers_needle', "Weaver's Needle", 'Throws three spears of wind'), [('minecraft:string', (12, 24)), ('minecraft:feather', (6, 12)), (f'{M}:storm_bottle', (2, 4))],
        'nest', 'weaver_ground', 'Weaver Ground', 'Bring glass bottles', air(0xD9A26C, 0xD09A66, 0x8A5A3C, 0x3A2014, 0xB08A50, 'white_ash', 0.012, 'ambient.basalt_deltas.loop', 1.2),
        lies('ground', 0, ['?ad_astra:martian_wastelands'], 34, 902718364), ('Storm in a Bottle', 'Unravel the Gustwright')),
    'vesper': ('Vesper', ('dusk_ear', 'Dusk Ear', 'A call that shows everything alive nearby, and slows it'), [(f'{M}:dusk_bell', (2, 4)), ('minecraft:leather', (8, 16)), ('minecraft:amethyst_shard', (6, 12))],
        'bells', 'bell_cave', 'Bell Cave', 'She cannot see you. Hush', air(0x1C1214, 0x1A1012, 0x4A2A30, 0x100A0C, 0x5A4038, 'ash', 0.004, 'ambient.crimson_forest.loop', 0.6),
        lies('buried', 46, ['?alexscaves:forlorn_hollows', '?ad_astra:martian_wastelands'], 32, 275190438), ('For Whom the Bell', 'Let Vesper ring her own knell')),
    'sporestag': ('Sporestag', ('crown_cap', 'Crown Cap', 'Throws you up and forward, and leaves spores behind you'), [('minecraft:shroomlight', (6, 12)), ('minecraft:moss_block', (12, 24)), ('minecraft:leather', (6, 12))],
        'glade', 'crown_glade', 'Crown Glade', 'The way up is to bounce', air(0xE8A860, 0xD8944C, 0x7A8A3A, 0x2A3014, 0x7A9A40, 'crimson_spore', 0.01, None, 0.9),
        lies('ground', 0, ['?quicreate:venus_fungal_forest', '?ad_astra:venus_wastelands'], 32, 519203377), ('Buck Stops Here', 'Bring down the Sporestag from above')),
    'halflife': ('Halflife', ('half_life', 'Half Life', 'Two gobs of acid that go on burning where they land'), [('minecraft:slime_ball', (16, 32)), ('minecraft:verdant_froglight', (4, 8)), ('minecraft:emerald', (4, 8))],
        'pit', 'glow_pit', 'Glow Pit', 'If it falls apart, make sure all of it does', air(0x1C2A10, 0x182410, 0x4A7A20, 0x10200A, 0x6A9A30, 'warped_spore', 0.01, 'ambient.warped_forest.loop', 0.8),
        lies('buried', 44, ['?alexscaves:toxic_caves', '?ad_astra:infernal_venus_barrens'], 30, 860114293), ('Half-Lived', 'Bring both halves of the Halflife down at once')),
    'meridian': ('Meridian', ('sunlit_shard', 'Sunlit Shard', 'Burns a line through whatever you look at'), [('minecraft:gold_ingot', (12, 24)), ('minecraft:quartz', (16, 32)), ('minecraft:copper_ingot', (12, 24))],
        'dial', 'dial_floor', 'Dial Floor', 'Mind the mirrors: turn them, do not break them', air(0x1A0F0A, 0x2A1810, 0x6A4A3A, 0x1A0C08, 0x8A7A60, 'white_ash', 0.004, None, 2.0),
        lies('ground', 0, ['?quicreate:mercury_shattered_rift', '?ad_astra:mercury_deltas'], 30, 447190265), ('High Noon', "Turn the Meridian's own light on it")),
    'ferrox_azur': ('Ferrox and Azur', ('twin_poles', 'Twin Poles', 'Draws in what is near; sneak to throw it off'), [('minecraft:iron_ingot', (24, 48)), ('minecraft:redstone', (12, 24)), ('minecraft:lapis_lazuli', (12, 24))],
        'lodeyard', 'lode_yard', 'Lode Yard', 'Stand between them. Then do not', air(0x141420, 0x12121C, 0x3A3A5A, 0x0A0A14, 0x6A6A80, 'white_ash', 0.002, 'ambient.basalt_deltas.loop', 0.5),
        lies('buried', 44, ['?alexscaves:magnetic_caves', '?ad_astra:mercury_deltas'], 30, 733901825), ('Opposites Attract', 'Introduce Ferrox to Azur')),
    'kilnback': ('Kilnback', ('kiln_heart', 'Kiln Heart', 'Throws a fan of slag that goes on burning'), [('minecraft:basalt', (32, 64)), ('minecraft:magma_cream', (8, 16)), ('minecraft:blaze_powder', (8, 16))],
        'slagworks', 'slag_works', 'Slag Works', 'Five valves in the floor. Lead it over them', air(0x2A1008, 0x24120C, 0x6A3A2A, 0x1A0A06, 0x8A5A3A, 'ash', 0.03, 'ambient.basalt_deltas.loop', 2.0),
        lies('ground', 0, ['?ad_astra:mercury_deltas', '?quicreate:mercury_shattered_rift'], 32, 206637184), ('Put a Lid on It', 'Quench the Kilnback three times')),
    'tuskfall': ('Tuskfall', ('glacier_tusk', 'Glacier Tusk', 'Two rows of ice, straight ahead'), [('minecraft:blue_ice', (12, 24)), ('minecraft:bone', (16, 32)), ('minecraft:leather', (12, 24))],
        'pass', 'frozen_pass', 'Frozen Pass', 'Look at who is in the ice before you break it', air(0x9AC4E0, 0xBFD8E8, 0x3A6A9A, 0x1A2A4A, 0x9ABAC8, 'snowflake', 0.02, None, -0.5),
        lies('ground', 0, ['?ad_astra:glacio_ice_peaks', '?ad_astra:glacio_snowy_barrens'], 32, 390051726), ('Ice Breaker', 'Take the glacier off Tuskfall')),
    'driftback': ('Driftback', ('tide_shell', 'Tide Shell', 'Pushes everything back, like a wave going out'), [('minecraft:scute', (8, 16)), ('minecraft:prismarine_crystals', (12, 24)), ('minecraft:nautilus_shell', (3, 6))],
        'isle', 'drift_isle', 'Drift Isle', 'What a nice little island', air(0x78B8F0, 0xB8DCF0, 0x2A7AB0, 0x0A2A4A, 0x5FA03A, None, 0, None, 0.7),
        lies('ground', -2, ['minecraft:ocean', 'minecraft:deep_ocean', 'minecraft:lukewarm_ocean', 'minecraft:deep_lukewarm_ocean', 'minecraft:warm_ocean'], 40, 577120394), ('No Man Is', 'Take the island out from under the Driftback')),
    'wreckhermit': ('Wreckhermit', ('deck_gun', 'Deck Gun', 'One cannonball, wherever you are looking'), [('minecraft:gunpowder', (12, 24)), ('minecraft:chain', (6, 12)), ('minecraft:nautilus_shell', (3, 6))],
        'shoals', 'wreck_shoals', 'Wreck Shoals', 'Not all of these ships are empty', air(0x8AA8B8, 0xA8BCC4, 0x3A6A80, 0x0E2A38, 0x8A9A5A, None, 0, None, 0.5),
        lies('ground', -1, ['minecraft:ocean', 'minecraft:cold_ocean', 'minecraft:deep_cold_ocean', 'minecraft:beach', 'minecraft:stony_shore'], 36, 128840557), ('Out of House and Home', 'Leave the Wreckhermit nothing to wear')),
}
READY = [b for b in BESTIARY if os.path.exists(f'{A}/textures/entity/{b}.png')]

# ------------------------------------------------------------------ blocks: name, English, shape, tool
SHOVEL = ('bone_dust', 'regolith')
CUBES = {'hollowstone': 'Hollowstone', 'hollowstone_bricks': 'Hollowstone Bricks', 'cracked_hollowstone_bricks': 'Cracked Hollowstone Bricks', 'chiseled_hollowstone': 'Chiseled Hollowstone', 'bone_dust': 'Bone Dust', 'amber': 'Amber',
         'cooled_slag': 'Cooled Slag', 'regolith': 'Regolith', 'crater_rock': 'Crater Rock', 'star_crystal': 'Star Crystal'}
OTHERS = {'bone_gate': 'Bone Gate', 'rat_hoard': "Rat's Hoard", 'moth_lamp': 'Moth Lamp', 'dusk_bell': 'Dusk Bell'}
ALL = {**CUBES, **OTHERS}
for b in CUBES:
    put(f'{A}/models/block/{b}.json', {'parent': 'block/cube_all', 'textures': {'all': T(b)}})
    put(f'{A}/blockstates/{b}.json', {'variants': {'': {'model': T(b)} if b not in SHOVEL else [{'model': T(b), 'y': y} for y in (0, 90, 180, 270)]}})
# a nest of straw and sculk with things stuck in it
def lump(a, b, r=0, tex='#all'): return {'from': a, 'to': b, **({'rotation': {'origin': [8, 0, 8], 'axis': 'y', 'angle': r}} if r else {}), 'faces': {d: {'texture': tex} for d in SIDES}}
for n in ('rat_hoard', 'rat_hoard_echo'):
    put(f'{A}/models/block/{n}.json', {'parent': 'block/block', 'textures': {'particle': T('rat_hoard'), 'all': T(n), 'gold': 'minecraft:block/raw_gold_block', 'shard': 'minecraft:block/amethyst_block', 'copper': 'minecraft:block/cut_copper'}, 'elements': [
        lump([1, 0, 1], [15, 6, 15]), lump([3, 6, 3], [13, 10, 13], 22.5), lump([5, 10, 5], [11, 13, 11], -22.5),
        lump([12, 3, 2], [15, 8, 5], 0, '#gold'), lump([2, 5, 10], [5, 9, 14], 22.5, '#copper'), lump([7, 9, 11], [9, 16, 13], 45, '#shard'), lump([10, 8, 4], [12, 13, 6], -22.5, '#shard')]})
put(f'{A}/blockstates/rat_hoard.json', {'variants': {'echo=false': {'model': T('rat_hoard')}, 'echo=true': {'model': T('rat_hoard_echo')}}})
# a lamp: a globe in a little frame; a bell: a standing stone with a hollow in it
for n in ('moth_lamp', 'moth_lamp_lit'):
    put(f'{A}/models/block/{n}.json', {'parent': 'block/block', 'textures': {'particle': 'minecraft:block/quartz_block_side', 'all': 'minecraft:block/quartz_block_side', 'glass': T(n)}, 'elements': [
        lump([4, 0, 4], [12, 2, 12]), lump([4, 11, 4], [12, 13, 12]), lump([6, 13, 6], [10, 14, 10]), lump([5, 2, 5], [11, 11, 11], 0, '#glass'), *[lump([x, 2, z], [x + 1, 11, z + 1]) for x in (4, 11) for z in (4, 11)]]})
put(f'{A}/blockstates/moth_lamp.json', {'variants': {'lit=false': {'model': T('moth_lamp')}, 'lit=true': {'model': T('moth_lamp_lit')}}})
put(f'{A}/models/block/dusk_bell.json', {'parent': 'block/block', 'textures': {'particle': T('dusk_bell'), 'all': T('dusk_bell'), 'in': 'minecraft:block/amethyst_block'}, 'elements': [
    lump([3, 0, 3], [13, 3, 13]), lump([4, 3, 4], [12, 6, 12]), lump([4, 6, 4], [6, 13, 12]), lump([10, 6, 4], [12, 13, 12]), lump([4, 13, 4], [12, 16, 12]), lump([7, 6, 7], [9, 12, 9], 45, '#in')]})
put(f'{A}/blockstates/swell.json', {'variants': {'': {'model': T('swell')}}}); put(f'{A}/models/block/swell.json', {'textures': {'particle': 'minecraft:block/water_still'}})
put(f'{A}/blockstates/dusk_bell.json', {'variants': {'': {'model': T('dusk_bell')}}})
put(f'{A}/models/block/bone_gate.json', {'parent': 'block/cube_all', 'render_type': 'minecraft:cutout', 'textures': {'all': T('bone_gate')}})
put(f'{A}/models/block/bone_gate_open.json', {'parent': 'block/block', 'render_type': 'minecraft:cutout', 'textures': {'particle': T('bone_gate'), 'all': T('bone_gate')},
    'elements': [el([x, 14, 6], [x + 3, 16, 9], {d: f('#all', [1, 0, 4, 2]) for d in ('north', 'south', 'east', 'west', 'down')}) for x in (1, 6, 11)]})
put(f'{A}/blockstates/bone_gate.json', {'variants': {'open=false': {'model': T('bone_gate')}, 'open=true': {'model': T('bone_gate_open')}}})
for b, name in ALL.items():
    put(f'{A}/models/item/{b}.json', {'parent': T(b)}); ENGLISH[f'block.{M}.{b}'] = name

# ------------------------------------------------------------------ items: name, English, how it is held, what the tooltip says
ITEMS = {'mask_fragment': ('Mask Fragment', 'generated', None), 'weld_lens': ('Weld Lens', 'generated', None), 'lodestar_sting': ('Lodestar Sting', 'generated', None),
         'herd_horn': ('Herd Horn', 'generated', 'Blow it: three of the herd run where you look'), 'echo_tooth': ('Echo Tooth', 'handheld', 'Use it on the ground: a row of sculk spurs')}
ITEMS['storm_bottle'] = ('Bottled Gale', 'generated', 'Throw it. It is a long way from calm')
ITEMS.update({})
ITEMS.update({BESTIARY[b][1][0]: (BESTIARY[b][1][1], 'generated', BESTIARY[b][1][2]) for b in BESTIARY})
for i, (name, how, tip) in ITEMS.items():
    put(f'{A}/models/item/{i}.json', {'parent': f'item/{how}', 'textures': {'layer0': f'{M}:item/{i}'}}); ENGLISH[f'item.{M}.{i}'] = name
    if tip: ENGLISH[f'item.{M}.{i}.tip'] = tip

# ------------------------------------------------------------------ creatures: name, English, has an egg
CREATURES = {'forlorn_fossil': ('Forlorn Fossil', 1), 'smeltcoil': ('Smeltcoil', 1), 'cratersting': ('Cratersting', 1), 'star_mite': ('Star Mite', 1), 'rat_king': ('Sculk Rat King', 1), 'sculk_rat': ('Sculk Rat', 1),
             **{b: (BESTIARY[b][0], 1) for b in READY},
             'slag_glob': ('Slag', 0), 'star_spike': ('Star Spike', 0), 'star_seed': ('Fallen Star', 0), 'face_piece': ('Shard of a Face', 0), 'herd_beast': ('One of the Herd', 0), 'ground_spike': ('Spike', 0),
             'shot': ('Projectile', 0), 'field': ('Hazard', 0), 'ray': ('Beam', 0), 'prop': ('Thing', 0), 'critter': ('Small Fry', 0)}
for i, (name, egg) in CREATURES.items():
    ENGLISH[f'entity.{M}.{i}'] = name
    if egg: put(f'{A}/models/item/{i}_spawn_egg.json', {'parent': 'item/template_spawn_egg'}); ENGLISH[f'item.{M}.{i}_spawn_egg'] = f'{name} Spawn Egg'

# ------------------------------------------------------------------ loot
def drop(item, n=None, extra=None):
    e = {'type': 'minecraft:item', 'name': item}
    if n: e['functions'] = [{'function': 'minecraft:set_count', 'count': n if isinstance(n, int) else {'type': 'minecraft:uniform', 'min': n[0], 'max': n[1]}}] + (extra or [])
    return {'rolls': 1, 'entries': [e]}
for b in ALL: put(f'{D}/loot_tables/blocks/{b}.json', {'type': 'minecraft:block', 'pools': [{**drop(f'{M}:{b}'), 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
more = [{'function': 'minecraft:looting_enchant', 'count': {'min': 0, 'max': 1}}]
def loot(who, *pools): put(f'{D}/loot_tables/entities/{who}.json', {'type': 'minecraft:entity', 'pools': list(pools)})
loot('forlorn_fossil', drop(f'{M}:herd_horn'), drop(f'{M}:mask_fragment', (5, 9)), drop(f'{M}:amber', (6, 12)), drop('minecraft:bone_block', (12, 24)), drop('minecraft:diamond', (2, 5)))
loot('smeltcoil', drop(f'{M}:weld_lens'), drop(f'{M}:cooled_slag', (16, 32)), drop('minecraft:iron_ingot', (12, 24)), drop('minecraft:copper_ingot', (12, 24)))
loot('cratersting', drop(f'{M}:lodestar_sting'), drop(f'{M}:star_crystal', (10, 18)), drop('minecraft:amethyst_shard', (16, 32)), drop('minecraft:diamond', (2, 5)))
loot('star_mite', drop('minecraft:amethyst_shard', (0, 1), more))
loot('rat_king', drop(f'{M}:echo_tooth'), drop(f'{M}:rat_hoard', (2, 4)), drop('minecraft:echo_shard', (4, 8)), drop('minecraft:sculk', (12, 24)), drop('minecraft:diamond', (2, 5)))
for b in READY: loot(b, drop(f'{M}:{BESTIARY[b][1][0]}'), *[drop(i, n) for i, n in BESTIARY[b][2]], drop('minecraft:diamond', (3, 6)))
loot('sculk_rat', drop('minecraft:sculk_vein', (0, 1), more))

# ------------------------------------------------------------------ recipes
def shaped(name, rows, key, n=1): put(f'{D}/recipes/{name}.json', {'type': 'minecraft:crafting_shaped', 'pattern': rows, 'key': {k: ({'tag': v[1:]} if v[0] == '#' else {'item': v}) for k, v in key.items()}, 'result': {'item': f'{M}:{name}', 'count': n}})
shaped('moth_lamp', ['QQQ', 'GTG', 'QQQ'], {'Q': 'minecraft:quartz', 'G': '#forge:glass/colorless', 'T': 'minecraft:torch'}, 2)
shaped('hollowstone_bricks', ['SS', 'SS'], {'S': f'{M}:hollowstone'}, 4)
shaped('chiseled_hollowstone', ['SS', 'SS'], {'S': f'{M}:hollowstone_bricks'}, 4)
put(f'{D}/recipes/hollowstone.json', {'type': 'minecraft:crafting_shapeless', 'ingredients': [{'item': 'minecraft:cobbled_deepslate'}, {'item': 'minecraft:mud'}], 'result': {'item': f'{M}:hollowstone', 'count': 2}})
put(f'{D}/recipes/bone_dust.json', {'type': 'minecraft:crafting_shapeless', 'ingredients': [{'item': 'minecraft:bone_block'}, {'tag': 'minecraft:sand'}, {'tag': 'minecraft:sand'}], 'result': {'item': f'{M}:bone_dust', 'count': 4}})
put(f'{D}/recipes/cracked_hollowstone_bricks.json', {'type': 'minecraft:smelting', 'ingredient': {'item': f'{M}:hollowstone_bricks'}, 'result': f'{M}:cracked_hollowstone_bricks', 'experience': 0.1, 'cookingtime': 200})

# ------------------------------------------------------------------ tags ('?' = only if that mod is there)
def tag(p, v): put(f'{R}/data/{p}.json', {'replace': False, 'values': [{'id': x[1:], 'required': False} if x[0] == '?' else x for x in v]})
STONES = ['hollowstone', 'hollowstone_bricks', 'cracked_hollowstone_bricks', 'chiseled_hollowstone']
tag(f'{M}/tags/blocks/fossil_breaks', [f'{M}:{b}' for b in STONES + ['bone_dust']] + ['minecraft:bone_block', f'{M}:amber', 'minecraft:dripstone_block'])
tag(f'{M}/tags/blocks/smeltcoil_breaks', ['minecraft:basalt', 'minecraft:smooth_basalt', 'minecraft:polished_basalt', 'minecraft:blackstone', 'minecraft:magma_block', f'{M}:cooled_slag'])
tag(f'{M}/tags/blocks/rat_king_breaks', [f'{M}:rat_hoard', 'minecraft:raw_copper_block', 'minecraft:barrel', 'minecraft:amethyst_block', 'minecraft:packed_mud', 'minecraft:sculk'])
tag(f'{M}/tags/blocks/rat_king_cheese', ['?ad_astra:cheese_block', '?#forge:storage_blocks/cheese', '?#forge:cheese_blocks'])
tag('minecraft/tags/blocks/mineable/pickaxe', [f'{M}:{b}' for b in ALL if b not in SHOVEL + ('rat_hoard',)])
tag('minecraft/tags/blocks/mineable/shovel', [f'{M}:{b}' for b in SHOVEL])
tag('minecraft/tags/blocks/mineable/hoe', [f'{M}:rat_hoard'])
# Ad Astra: these are at home where there is no air
SPACE = ['critter', *READY, 'rat_king', 'sculk_rat', 'smeltcoil', 'cratersting', 'star_mite', 'forlorn_fossil']
for t in ('can_survive_in_space', 'lives_without_oxygen', 'can_survive_extreme_cold', 'can_survive_extreme_heat'): tag(f'ad_astra/tags/entity_types/{t}', [f'{M}:{e}' for e in SPACE])

# ------------------------------------------------------------------ what the Rat King sells: an item more or less is one line in rat_king_trades/moon.json
D1 = lambda n: {'item': 'minecraft:diamond', 'count': n}
put(f'{D}/rat_king_trades/moon.json', {'trades': [{'cost': D1(c), 'result': {'item': i, 'count': n}} for c, i, n in (
    (1, 'minecraft:echo_shard', 2), (1, 'ad_astra:ice_shard', 8), (1, 'ad_astra:cheese', 12), (2, 'ad_astra:desh_ingot', 3), (1, 'minecraft:amethyst_shard', 16), (1, 'minecraft:ender_pearl', 4),
    (1, 'minecraft:sculk', 16), (2, 'minecraft:sculk_sensor', 1), (4, 'minecraft:sculk_shrieker', 1), (3, 'minecraft:sculk_catalyst', 1), (8, 'minecraft:recovery_compass', 1), (1, f'{M}:rat_hoard', 1))]})

# ------------------------------------------------------------------ arenas: name, English, biome, what the command says, where it generates
ARENAS = {
    'smeltcoil': ('cinder_shelf', 'Cinder Shelf', 'Something sleeps under the middle of it', air(0x5A3A34, 0x4A2C26, 0x4C6559, 0x1A1410, 0x6B5A3C, 'ash', 0.045, 'ambient.basalt_deltas.loop', 2.0), None),
    'cratersting': ('still_crater', 'Still Crater', 'That is not a boulder in the middle', air(0x05050C, 0x0C0B18, 0x4B4E86, 0x0C0B18, 0x7F7F92, 'white_ash', 0.004, None, 0.0), None),
    'boneyard': ('boneyard', 'Boneyard', 'Mind the heap', air(0x3A2E24, 0x2A2019, 0x5C5138, 0x1A140C, 0x7A6A45, 'white_ash', 0.008, None, 0.8),
                 dict(name='boneyard', biomes=['#minecraft:is_overworld'], where='buried', depth=52, tunnel=False, spacing=36, separation=14, salt=734120951)),
    'warren': ('sculk_warren', 'Sculk Warren', 'He is only asleep. They all are', air(0x0A1518, 0x0A1A1E, 0x1E5A5C, 0x061214, 0x2E5A52, 'warped_spore', 0.003, 'ambient.warped_forest.loop', 0.3),
               dict(name='sculk_warren', biomes=['?ad_astra:lunar_wastelands', '?quicreate:lunar_cratered_maria'], where='buried', depth=30, tunnel=True, spacing=22, separation=9, salt=518840273)),
    **{BESTIARY[b][3]: (BESTIARY[b][4], BESTIARY[b][5], BESTIARY[b][6], BESTIARY[b][7], dict(BESTIARY[b][8], name=BESTIARY[b][4])) for b in READY},
}
for a, (biome, name, says, look, gen) in ARENAS.items():
    put(f'{D}/worldgen/biome/{biome}.json', look); ENGLISH[f'biome.{M}.{biome}'] = name; ENGLISH[f'command.{M}.arena_{a}'] = f'Built the {name} (%s blocks). {says}'
    if not gen: continue
    n = gen['name']; tag(f'{M}/tags/worldgen/biome/has_structure/{n}', gen['biomes'])
    put(f'{D}/worldgen/structure/{n}.json', {'type': f'{M}:arena', 'biomes': f'#{M}:has_structure/{n}', 'step': 'underground_structures' if gen['where'] == 'buried' else 'surface_structures', 'spawn_overrides': {'monster': {'bounding_box': 'full', 'spawns': []}},
        'terrain_adaptation': 'none', 'arena': a, 'where': gen['where'], 'depth': gen['depth'], 'tunnel': gen['tunnel']})
    put(f'{D}/worldgen/structure_set/{n}.json', {'structures': [{'structure': f'{M}:{n}', 'weight': 1}], 'placement': {'type': 'minecraft:random_spread', 'spacing': gen['spacing'], 'separation': gen['separation'], 'salt': gen['salt']}})

for p in ('streak', 'star_streak', 'soul_streak', 'hue_streak'): put(f'{A}/particles/{p}.json', {'textures': [f'{M}:streak']})

# ------------------------------------------------------------------ advancements
def adv(name, icon, title, says, crit, parent='root', frame='challenge'):
    d = {'icon': {'item': icon}, 'title': {'translate': f'advancements.{M}.{name}.title'}, 'description': {'translate': f'advancements.{M}.{name}.description'}, 'frame': frame}
    if not parent: d['background'] = f'{M}:textures/block/hollowstone_bricks.png'
    put(f'{D}/advancements/{name}.json', {**({'parent': f'{M}:{parent}'} if parent else {}), 'display': d, 'criteria': {'done': crit}})
    ENGLISH[f'advancements.{M}.{name}.title'] = title; ENGLISH[f'advancements.{M}.{name}.description'] = says
kill = lambda who: {'trigger': 'minecraft:player_killed_entity', 'conditions': {'entity': {'type': f'{M}:{who}'}}}
bosses = ['forlorn_fossil', 'smeltcoil', 'cratersting', 'rat_king', *READY]
put(f'{D}/tags/entity_types/bosses.json', {'replace': False, 'values': [f'{M}:{b}' for b in bosses]})
adv('root', f'{M}:mask_fragment', 'Forlorn Fossil', 'Hurt something far bigger than you', {'trigger': 'minecraft:player_hurt_entity', 'conditions': {'entity': {'type': f'#{M}:bosses'}}}, None, 'task')
adv('win', f'{M}:herd_horn', 'Laid to Rest', 'Choke the Forlorn Fossil, break its face and put out the amber', kill('forlorn_fossil'))
adv('crater', f'{M}:lodestar_sting', 'Not a Leg to Stand On', 'Bring down the Cratersting', kill('cratersting'))
adv('smelt', f'{M}:weld_lens', 'Gone Cold', 'Break up the Smeltcoil', kill('smeltcoil'))
adv('rat', f'{M}:echo_tooth', 'Uneasy Lies the Head', 'Bring down the Sculk Rat King', kill('rat_king'))
for b in READY: adv(b, f'{M}:{BESTIARY[b][1][0]}', *BESTIARY[b][9], kill(b))
adv('cheese', 'minecraft:yellow_glazed_terracotta', 'The Moon Is Made Of', 'End a fight with a block of cheese', {'trigger': 'minecraft:impossible'}, 'root', 'goal')

put(f'{A}/lang/en_us.json', ENGLISH)
put(f'{R}/pack.mcmeta', {'pack': {'description': 'Forlorn Fossil', 'pack_format': 15}})

package dev.openrune.cache

import dev.openrune.cache.filestore.Cache
import dev.openrune.cache.filestore.definition.data.*
import dev.openrune.cache.filestore.definition.decoder.*
import java.nio.file.Path

object CacheManager {

    lateinit var cache: Cache
    var cacheRevision = -1

    private val npcs = mutableMapOf<Int, NpcType>()
    private val objects = mutableMapOf<Int, ObjectType>()
    private val items = mutableMapOf<Int, ItemType>()
    private val varbits = mutableMapOf<Int, VarBitType>()
    private val varps = mutableMapOf<Int, VarpType>()
    private val anims = mutableMapOf<Int, SequenceType>()
    private val enums = mutableMapOf<Int, EnumType>()
    private val healthBars = mutableMapOf<Int, HealthBarType>()
    private val hitsplats = mutableMapOf<Int, HitSplatType>()
    private val structs = mutableMapOf<Int, StructType>()
    private val dbtables = mutableMapOf<Int, DBTableType>()
    private val dbrows = mutableMapOf<Int, DBRowType>()

    fun init(cachePath: Path, cacheRevision: Int) {
        println("Attempting to load cache from: $cachePath")
        println("Expected cache revision: $cacheRevision")
        
        // Try to detect cache version from CRC/metadata
        try {
            val loadedCache = Cache.load(cachePath, false)
            println("Cache loaded successfully, initializing decoders...")
            init(loadedCache, cacheRevision)
        } catch (e: Exception) {
            System.err.println("CRITICAL ERROR: Failed to load cache from $cachePath")
            System.err.println("Make sure:")
            System.err.println("  1. The cache directory exists and contains .dat2 and .idx files")
            System.err.println("  2. The cache is not corrupted")
            System.err.println("  3. The cache is actually for revision $cacheRevision")
            throw e
        }
    }

    @JvmStatic
    fun init(cache: Cache, cacheRevision: Int) {
        // Set cache and revision BEFORE loading decoders so they can access it
        this.cacheRevision = cacheRevision
        this.cache = cache
        
        println("Loading cache definitions for revision $cacheRevision...")
        
        try {
            println("  Loading NPCs...")
            npcs.putAll(NPCDecoder().load(cache))
            println("  Loaded ${npcs.size} NPCs")
            
            println("  Loading Objects...")
            objects.putAll(ObjectDecoder().load(cache))
            println("  Loaded ${objects.size} Objects")
            
            println("  Loading Items...")
            items.putAll(ItemDecoder().load(cache))
            println("  Loaded ${items.size} Items")
            
            println("  Loading Varbits...")
            varbits.putAll(VarBitDecoder().load(cache))
            println("  Loaded ${varbits.size} Varbits")
            
            println("  Loading Varps...")
            varps.putAll(VarDecoder().load(cache))
            println("  Loaded ${varps.size} Varps")
            
            println("  Loading Animations...")
            anims.putAll(SequenceDecoder().load(cache))
            println("  Loaded ${anims.size} Animations")
            
            println("  Loading Enums...")
            enums.putAll(EnumDecoder().load(cache))
            println("  Loaded ${enums.size} Enums")
            
            println("  Loading HealthBars...")
            healthBars.putAll(HealthBarDecoder().load(cache))
            println("  Loaded ${healthBars.size} HealthBars")
            
            println("  Loading Hitsplats...")
            hitsplats.putAll(HitSplatDecoder().load(cache))
            println("  Loaded ${hitsplats.size} Hitsplats")
            
            println("  Loading Structs...")
            structs.putAll(StructDecoder().load(cache))
            println("  Loaded ${structs.size} Structs")
            
            println("  Loading DBTables...")
            dbtables.putAll(DBTableDecoder().load(cache))
            println("  Loaded ${dbtables.size} DBTables")
            
            println("  Loading DBRows...")
            dbrows.putAll(DBRowDecoder().load(cache))
            println("  Loaded ${dbrows.size} DBRows")
            
            println("Cache definitions loaded successfully!")
        } catch (e: Exception) {
            System.err.println("ERROR: Failed to load cache definitions!")
            System.err.println("Cache revision: $cacheRevision")
            System.err.println("Error: ${e.message}")
            System.err.println("\nPossible solutions:")
            System.err.println("  1. Verify your cache is actually revision $cacheRevision")
            System.err.println("  2. Try downloading a fresh revision $cacheRevision cache")
            System.err.println("  3. Check if your cache files are corrupted")
            System.err.println("  4. Ensure main_file_cache.dat2 and .idx files exist")
            e.printStackTrace()
            throw RuntimeException("Failed to initialize cache - see error above for details", e)
        }
    }

    private inline fun <T> getOrDefault(map: Map<Int, T>, id: Int, default: T, typeName: String): T {
        return map.getOrDefault(id, default).also {
            if (id == -1) println("$typeName with id $id is missing.")
        }
    }

    fun getNpc(id: Int) = npcs[id] ?: throw IllegalStateException("Could not find Npc with id: $id")
    fun getObject(id: Int) = objects[id] ?: throw IllegalStateException("Could not find Object with id: $id")
    fun getItem(id: Int) = items[id] ?: throw IllegalStateException("Could not find Item with id: $id")
    fun getVarbit(id: Int) = varbits[id] ?: throw IllegalStateException("Could not find Varbit with id: $id")
    fun getVarp(id: Int) = varps[id] ?: throw IllegalStateException("Could not find Varp with id: $id")
    fun getAnim(id: Int) = anims[id] ?: throw IllegalStateException("Could not find Anim with id: $id")
    fun getEnum(id: Int) = enums[id] ?: throw IllegalStateException("Could not find Enum with id: $id")
    fun getHealthBar(id: Int) = healthBars[id] ?: throw IllegalStateException("Could not find HealthBar with id: $id")
    fun getHitsplat(id: Int) = hitsplats[id] ?: throw IllegalStateException("Could not find Hitsplat with id: $id")
    fun getStruct(id: Int) = structs[id] ?: throw IllegalStateException("Could not find Struct with id: $id")
    fun getDBTable(id: Int) = dbtables[id] ?: throw IllegalStateException("Could not find DBTable with id: $id")
    fun getDBRow(id: Int) = dbrows[id] ?: throw IllegalStateException("Could not find DBRow with id: $id")
    fun getNpcOrDefault(id: Int) = getOrDefault(npcs, id, NpcType(), "Npc")
    fun getObjectOrDefault(id: Int) = getOrDefault(objects, id, ObjectType(), "Object")
    fun getItemOrDefault(id: Int) = getOrDefault(items, id, ItemType(), "Item")
    fun getVarbitOrDefault(id: Int) = getOrDefault(varbits, id, VarBitType(), "Varbit")
    fun getVarpOrDefault(id: Int) = getOrDefault(varps, id, VarpType(), "Varp")
    fun getAnimOrDefault(id: Int) = getOrDefault(anims, id, SequenceType(), "Anim")
    fun getEnumOrDefault(id: Int) = getOrDefault(enums, id, EnumType(), "Enum")
    fun getHealthBarOrDefault(id: Int) = getOrDefault(healthBars, id, HealthBarType(), "HealthBar")
    fun getHitsplatOrDefault(id: Int) = getOrDefault(hitsplats, id, HitSplatType(), "Hitsplat")
    fun getStructOrDefault(id: Int) = getOrDefault(structs, id, StructType(), "Struct")

    fun findScriptId(name: String): Int {
        val cacheName = "[clientscript,$name]"
        return cache.archiveId(CLIENTSCRIPT, cacheName).also { id ->
            if (id == -1) println("Unable to find script: $cacheName")
        }
    }

    // Size methods
    fun npcSize() = npcs.size
    fun objectSize() = objects.size
    fun itemSize() = items.size
    fun varbitSize() = varbits.size
    fun varpSize() = varps.size
    fun animSize() = anims.size
    fun enumSize() = enums.size
    fun healthBarSize() = healthBars.size
    fun hitsplatSize() = hitsplats.size
    fun structSize() = structs.size

    // Bulk getters
    fun getNpcs() = npcs.toMap()
    fun getObjects() = objects.toMap()
    fun getItems() = items.toMap()
    fun getVarbits() = varbits.toMap()
    fun getVarps() = varps.toMap()
    fun getAnims() = anims.toMap()
    fun getEnums() = enums.toMap()
    fun getHealthBars() = healthBars.toMap()
    fun getHitsplats() = hitsplats.toMap()
    fun getStructs() = structs.toMap()

    // Cache revision methods
    fun revisionIsOrAfter(rev: Int) = rev <= cacheRevision
    fun revisionIsOrBefore(rev: Int) = rev >= cacheRevision
    
}

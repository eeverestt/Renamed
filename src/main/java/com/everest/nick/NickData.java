package com.everest.nick;

import com.everest.nick.NickProfile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
//? if <26.1 {
import net.minecraft.util.datafix.DataFixTypes;
//?}
//? if <1.21.5 {
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
//?}
//? if >=26.1 {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
//? if >=1.21.5 {
/*import net.minecraft.world.level.saveddata.SavedDataType;
*///?}

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NickData extends SavedData {
    private static final Codec<NickData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.unboundedMap(Codec.STRING, NickProfile.CODEC)
                            .fieldOf("profiles")
                            .forGetter(data -> data.profiles)
            ).apply(instance, NickData::new)
    );

    //? if >=26.1 {
    /*private static final SavedDataType<NickData> TYPE = new SavedDataType<>(
            ResourceLocation.fromNamespaceAndPath("renamed", "nick_profiles"),
            NickData::new, CODEC, null
    );
    *///?} elif >=1.21.5 {
    /*private static final SavedDataType<NickData> TYPE = new SavedDataType<>(
            "renamed_nick_profiles", NickData::new, CODEC, DataFixTypes.LEVEL
    );
    *///?} else {
    private static final SavedData.Factory<NickData> FACTORY = new SavedData.Factory<>(
            NickData::new,
            (tag, registries) -> CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow(),
            DataFixTypes.LEVEL
    );

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return (CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, this).getOrThrow();
    }
    //?}

    private final Map<String, NickProfile> profiles;

    public NickData() {
        this(new HashMap<>());
    }

    private NickData(Map<String, NickProfile> profiles) {
        this.profiles = new HashMap<>(profiles);
    }

    public static NickData get(MinecraftServer server) {
        //? if >=26.1 {
        /*return server.getDataStorage().computeIfAbsent(TYPE);
        *///?} elif >=1.21.5 {
        /*return server.overworld().getDataStorage().computeIfAbsent(TYPE);
        *///?} else {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, "renamed_nick_profiles");
        //?}
    }

    public NickProfile get(UUID uuid) {
        return profiles.getOrDefault(uuid.toString(), NickProfile.DEFAULT);
    }

    public void set(UUID uuid, NickProfile profile) {
        profiles.put(uuid.toString(), profile);
        setDirty();
    }

    public Map<String, NickProfile> getAll() {
        return Map.copyOf(profiles);
    }
}

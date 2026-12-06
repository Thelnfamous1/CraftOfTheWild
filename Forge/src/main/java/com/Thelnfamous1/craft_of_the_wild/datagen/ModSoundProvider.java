package com.Thelnfamous1.craft_of_the_wild.datagen;

import com.Thelnfamous1.craft_of_the_wild.Constants;
import com.Thelnfamous1.craft_of_the_wild.init.SoundInit;
import com.nyfaria.craft_of_the_wild.registration.RegistryObject;
import net.minecraft.data.PackOutput;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.SoundDefinition;
import net.minecraftforge.common.data.SoundDefinitionsProvider;

public class ModSoundProvider extends SoundDefinitionsProvider {
    public ModSoundProvider(PackOutput generator, ExistingFileHelper helper) {
        super(generator, Constants.MODID, helper);
    }

    @Override
    public void registerSounds() {
        // SoundInit.SOUNDS.getEntries().forEach(this::addSound);
        this.addSound(SoundInit.STONE_TALUS_BOSS_MUSIC, 2);
        this.addSound(SoundInit.FROST_TALUS_BOSS_MUSIC, 2);
        this.addSound(SoundInit.STONE_TALUS_DEATH, 2);
        this.addSound(SoundInit.STONE_TALUS_HEADBUTT, 2);
        this.addSound(SoundInit.STONE_TALUS_HURT, 2);
        this.addSound(SoundInit.STONE_TALUS_POUND, 2);
        this.addSound(SoundInit.STONE_TALUS_SPAWN, 2);
        this.addSound(SoundInit.STONE_TALUS_REGENERATE_ARMS, 2);
        this.addSound(SoundInit.STONE_TALUS_THROW_ARMS, 2);
        this.addSound(SoundInit.STONE_TALUS_WALK, 2);
        this.addSound(SoundInit.STONE_TALUS_STUN, 2);
        this.addSound(SoundInit.STONE_TALUS_PUNCH, 2);
        this.addSound(SoundInit.STONE_TALUS_SHAKE, 2);
        this.addSound(SoundInit.STONE_TALUS_BREAK_ROCKS, 2);
        this.addSoundWithVariants(SoundInit.BEEDLE_ANGRY, 2, 0.5F);
        this.addSoundWithVariants(SoundInit.BEEDLE_SLEEP, 2, 0.5F);
        this.addSoundWithVariants(SoundInit.BEEDLE_SURPRISE, 2, 0.5F);
        this.addSoundWithVariants(SoundInit.BEEDLE_URGE, 2, 0.5F);
        this.addSound(SoundInit.MUSIC_LOST_CITY);
        this.addSound(SoundInit.MUSIC_STABLES);
        this.addSound(SoundInit.MUSIC_OF_THE_WILD);
        this.addSound(SoundInit.KASS_THEME);
        this.addSound(SoundInit.MUSIC_A_ROCKY_BALLAD, 2);
        this.addSound(SoundInit.MUSIC_AN_ICY_ROCKY_BALLAD, 2);

        this.addSound(SoundInit.FROST_TALUS_HEADBUTT, 2);
        this.addSound(SoundInit.FROST_TALUS_POUND, 2);
        this.addSound(SoundInit.FROST_TALUS_PUNCH, 2);
        this.addSound(SoundInit.FROST_TALUS_BREAK_ROCKS, 2);

        this.addSound(SoundInit.IGNEO_TALUS_HEADBUTT, 2);
        this.addSound(SoundInit.IGNEO_TALUS_POUND, 2);
        this.addSound(SoundInit.IGNEO_TALUS_PUNCH, 2);
        this.addSound(SoundInit.IGNEO_TALUS_BREAK_ROCKS, 2);

        this.addSound(SoundInit.STONE_PEBBLIT_WALK, 1);
        this.addSound(SoundInit.STONE_PEBBLIT_POUND, 1);

        this.addSound(SoundInit.KILTON_AGREE);
        this.addSound(SoundInit.KILTON_DISAPPOINTED);
        this.addSound(SoundInit.KILTON_FASCINATED);
        this.addSound(SoundInit.KILTON_LAUGH);
        this.addSound(SoundInit.KILTON_SCREAM);

        this.addSound(SoundInit.SPRING_HAMMER_SLAM, 1);
    }

    public void addSound(RegistryObject<SoundEvent> entry, float volume) {
        add(entry, SoundDefinition.definition().with(sound(entry.getId()).volume(volume)));
    }

    public void addSound(RegistryObject<SoundEvent> entry) {
        add(entry, SoundDefinition.definition().with(sound(entry.getId())));
    }

    public void addSoundWithVariants(RegistryObject<SoundEvent> entry, int amount, float volume) {
        SoundDefinition definition = SoundDefinition.definition();
        for(int i = 0; i < amount; i++){
            definition.with(sound(entry.getId().withSuffix("_" + i)).volume(volume));
        }
        add(entry, definition);
    }
}

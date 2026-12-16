# Kara Dedeler (Black Grandfathers) — CurseForge Yayın Paketi

## 1. CurseForge Proje Bilgileri (Kopyala - Yapıştır)

### Proje Adı / Title
```text
Kara Dedeler (Black Grandfathers)
```

### Özet / Summary
```text
Survive 15 days, watch found VHS tapes on a TV, manage your Brain Health bar, and face eerie night sounds and dark silhouettes inspired by the 1988 Kara Dedeler legend. (15 gün hayatta kal, yerdeki VHS kasetleri televizyonda izle, Beyin Sağlığı barını yönet ve 1988 Kara Dedeler efsanesinden esinlenen gece sesleri ile karanlık silüetlerle yüzleş.)
```

### Açıklama / Description
```text
Kara Dedeler (Black Grandfathers) is a 15-day found-tape horror mod. Find VHS tapes on the ground, play them on a TV to watch interviews and field logs, keep track of your Brain Health bar in the top-left corner, listen for door taps, door breaks, and "This place is ours, get out of here.", and survive dark silhouettes in low light and fog until Day 15.

Short Info About the 1988 Event: The Kara Dedeler Incident is an urban legend claimed to have taken place in 1988 around Davutlu Village in the Lüleburgaz district of Kırklareli, linked to a found-footage narrative with dark silhouettes in night fog and field/tape recordings, while local sources describe it as a fictional urban legend.

(Kara Dedeler, 15 günlük bir kayıp kaset korku modudur. Yerdeki VHS kasetleri bul, televizyonda oynatarak röportaj ve saha kayıtlarını izle, sol üstteki Beyin Sağlığı barını takip et, kapı tıkırtısı, kapı kırılması ve "Burası bizim, buradan çık." seslerine dikkat et ve 15. güne kadar karanlıkta/siste beliren karanlık silüetlerden hayatta kal.

1988 Olayı Hakkında Kısa Bilgi: Karadedeler Olayı, Kırklareli'nin Lüleburgaz ilçesine bağlı Davutlu Köyü çevresinde 1988 yılında geçtiği öne sürülen, gece sisindeki karanlık silüetler ile saha/kaset kayıtlarını içeren found-footage anlatısına dayanan ve yerel kaynaklarca kurgu/şehir efsanesi olarak ifade edilen bir şehir efsanesidir.)
```

---

## 2. Ortak Çekirdek Kodu (`src/common/java/com/karadedeler/mod/KaraDedelerModCore.java`)

```java
package com.karadedeler.mod;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class KaraDedelerModCore {
    private KaraDedelerModCore() {}

    public static final String MOD_ID = "kara_dedeler";
    public static final String MOD_NAME = "Kara Dedeler (Black Grandfathers)";
    public static final int TARGET_DAYS = 15;
    public static final long TICKS_PER_DAY = 24000L;
    public static final float MAX_SANITY = 100.0f;
    public static final int MAX_DARK_LIGHT_LEVEL = 7;

    public static final String SOUND_DOOR_TAP = "kara_dedeler:door_knock_tap";
    public static final String SOUND_DOOR_BREAK = "kara_dedeler:door_break_slam";
    public static final String SOUND_GET_OUT = "kara_dedeler:territory_warning_out";
    public static final String SOUND_VHS_INSERT = "kara_dedeler:vhs_tape_insert";
    public static final String SOUND_VHS_STATIC = "kara_dedeler:vhs_static_burst";
    public static final String SOUND_FOG_WHISPER = "kara_dedeler:fog_stalker_whisper";

    public static final String EVENT_INFO_1988 =
            "Short Info About the 1988 Event (1988 Olayı Hakkında Kısa Bilgi): The Kara Dedeler Incident is an urban legend "
            + "claimed to have taken place in 1988 around Davutlu Village in the Lüleburgaz district of Kırklareli, "
            + "linked to a found-footage narrative with dark silhouettes in night fog and field/tape recordings, while "
            + "local sources describe it as a fictional urban legend "
            + "(Karadedeler Olayı, Kırklareli'nin Lüleburgaz ilçesine bağlı Davutlu Köyü çevresinde 1988 yılında geçtiği "
            + "öne sürülen, gece sisindeki karanlık silüetler ile saha/kaset kayıtlarını içeren found-footage anlatısına "
            + "dayanan ve yerel kaynaklarca kurgu/şehir efsanesi olarak ifade edilen bir şehir efsanesidir).";

    public enum EndState {
        PLAYING,
        VICTORY_DAY_15,
        SANITY_COLLAPSE
    }

    public enum MonsterType {
        FOG_WATCHER(
                "fog_watcher",
                "Fog Watcher (Sisteki Gözcü)",
                0.14,
                28.0,
                1.2f,
                true
        ),
        KARADEDELER_SILHOUETTE(
                "kara_dedeler_silhouette",
                "Dark Silhouette (Karanlık Silüet)",
                0.24,
                22.0,
                2.3f,
                true
        ),
        THRESHOLD_SHADOW(
                "threshold_shadow",
                "Threshold Shadow (Eşik Gölgesi)",
                0.30,
                12.0,
                3.2f,
                false
        );

        public final String id;
        public final String label;
        public final double speed;
        public final double range;
        public final float drainPerSec;
        public final boolean freezesOnGaze;

        MonsterType(
                String id,
                String label,
                double speed,
                double range,
                float drainPerSec,
                boolean freezesOnGaze
        ) {
            this.id = id;
            this.label = label;
            this.speed = speed;
            this.range = range;
            this.drainPerSec = drainPerSec;
            this.freezesOnGaze = freezesOnGaze;
        }
    }

    public record TapeBroadcast(
            int tapeId,
            int storyDay,
            String channelName,
            String recordSource,
            String interviewOrNote,
            String audioCue,
            String soundEventId,
            float sanityCost
    ) {}

    public static final TapeBroadcast[] TAPES = new TapeBroadcast[] {
            new TapeBroadcast(
                    1,
                    1,
                    "CHANNEL 01 (KANAL 01) • VILLAGE INTERVIEW (KÖY RÖPORTAJI)",
                    "Witness Tape - Foggy Evening (Tanık Kaydı - Sisli Akşam)",
                    "\"Tall dark figures appeared by the treeline as evening fog settled; nobody wants to step outside.\" "
                    + "(\"Akşam sisi çökerken ağaçlık sınırında uzun, koyu gölgeler belirdi; kimse dışarı çıkmak istemiyor.\")",
                    "*Tap... tap... knocking sound on the door* (*Kapıda tık... tık... tıklama sesi*) — "
                    + "\"This place is ours, get out of here.\" (\"Burası bizim, buradan çık.\")",
                    SOUND_DOOR_TAP,
                    10.0f
            ),
            new TapeBroadcast(
                    2,
                    5,
                    "CHANNEL 02 (KANAL 02) • NIGHT RECORDING (GECE KAYDI)",
                    "Field Tape - Locked Doors (Saha Kaydı - Kilitli Kapılar)",
                    "\"Heavy footsteps and muffled voices are heard by the threshold despite locked doors; shadows draw closer as light fades.\" "
                    + "(\"Kapılar kapalı olmasına rağmen bahçede ve eşikte ağır adımlar duyuluyor; fener ışığı zayıfladıkça gölgeler yaklaşıyor.\")",
                    "*Hard slam and door breaking sound* (*Kapıya sert darbe ve kırılma sesi*) — "
                    + "\"This place is ours, get out of here.\" (\"Burası bizim, buradan çık.\")",
                    SOUND_DOOR_BREAK,
                    14.0f
            ),
            new TapeBroadcast(
                    3,
                    11,
                    "CHANNEL 03 (KANAL 03) • DAY 11 FOREST TAPE (11. GÜN ORMAN BANDI)",
                    "Tape Found Near Forest Edge (Orman Sınırında Bulunan Kayıt)",
                    "\"Heavy static on the eleventh-day reel; when the camera turns back, the silhouette looks one step closer.\" "
                    + "(\"On birinci gün bandında yoğun parazit var; kamerayı çevirdiğim an silüetin bir adım daha yaklaştığı görülüyor.\")",
                    "*Heavy VHS static and wind roar* (*Yoğun VHS paraziti ve rüzgâr uğultusu*) — "
                    + "\"This place is ours, get out of here.\" (\"Burası bizim, buradan çık.\")",
                    SOUND_VHS_STATIC,
                    18.0f
            ),
            new TapeBroadcast(
                    4,
                    14,
                    "CHANNEL 04 (KANAL 04) • FINAL TAPE (SON KASET)",
                    "Damaged Magnetic Tape - Days 14–15 (Bozuk Manyetik Kayıt - Gün 14–15)",
                    "\"The image breaks apart near the end. One clear warning remains: keep your light, do not look back, and survive until day 15.\" "
                    + "(\"Bantın sonunda görüntü dağılıyor. Tek net uyarı: Işığını koru, geriye bakma ve 15. güne kadar dayan.\")",
                    "*Door break echo and static* (*Kapı kırılma yankısı ve parazit*) — "
                    + "\"This place is ours, get out of here.\" (\"Burası bizim, buradan çık.\")",
                    SOUND_GET_OUT,
                    22.0f
            )
    };

    public static final class SessionState {
        public float sanity = MAX_SANITY;
        public int currentDay = 1;
        public boolean tvOn = false;
        public Integer insertedTapeId = null;
        public String lastScreenCaption = "TV is off. Find ground tapes and insert them. (Televizyon kapalı. Yerdeki kasetleri bulup tak.)";
        public String lastAudioCue = "";
        public String activeSoundToPlay = null;
        public long soundCooldownRemainingTicks = 0L;
        public EndState endState = EndState.PLAYING;
        private final Set<Integer> watchedTapeIds = new HashSet<>();

        public Set<Integer> getWatchedTapeIds() {
            return Collections.unmodifiableSet(watchedTapeIds);
        }

        public int getWatchedTapeCount() {
            return watchedTapeIds.size();
        }

        public int getSanityPercent() {
            return Math.max(0, Math.min(100, Math.round(sanity)));
        }

        public String getTopLeftHudText() {
            int displayedDay = Math.min(currentDay, TARGET_DAYS);
            return String.format(
                    "BRAIN HEALTH: %%%d (BEYİN SAĞLIĞI: %%%d) | DAY: %d/%d (GÜN: %d/%d) | TAPES: %d/%d (KASET: %d/%d)",
                    getSanityPercent(),
                    getSanityPercent(),
                    displayedDay,
                    TARGET_DAYS,
                    displayedDay,
                    TARGET_DAYS,
                    getWatchedTapeCount(),
                    TAPES.length,
                    getWatchedTapeCount(),
                    TAPES.length
            );
        }

        public int getSanityBarWidth(int maxWidth) {
            return Math.round((getSanityPercent() / 100.0f) * maxWidth);
        }

        public int getSanityBarColorArgb() {
            if (sanity > 60.0f) return 0xFF22C55E;
            if (sanity > 30.0f) return 0xFFF59E0B;
            return 0xFFEF4444;
        }
    }

    public static TapeBroadcast getTape(int tapeId) {
        for (TapeBroadcast tape : TAPES) {
            if (tape.tapeId() == tapeId) {
                return tape;
            }
        }
        return TAPES[0];
    }

    public static void insertAndPlayTapeOnTv(SessionState state, int tapeId) {
        if (state == null || state.endState != EndState.PLAYING) {
            return;
        }
        TapeBroadcast tape = getTape(tapeId);
        state.tvOn = true;
        state.insertedTapeId = tape.tapeId();
        state.watchedTapeIds.add(tape.tapeId());
        state.sanity = Math.max(0.0f, state.sanity - tape.sanityCost());
        state.lastScreenCaption = String.format(
                "[%s] %s — %s",
                tape.channelName(),
                tape.recordSource(),
                tape.interviewOrNote()
        );
        state.lastAudioCue = tape.audioCue();
        state.activeSoundToPlay = tape.soundEventId();
        state.soundCooldownRemainingTicks = 60L;
        refreshEndState(state);
    }

    public static void ejectOrTurnOffTv(SessionState state) {
        if (state == null) {
            return;
        }
        state.tvOn = false;
        state.insertedTapeId = null;
        state.lastScreenCaption = "Tape ejected. TV on standby. (Kaset çıkarıldı. Televizyon beklemede.)";
    }

    public static MonsterType chooseMonster(int day, float sanity, boolean nearDoorOrShelter, double distance) {
        if (sanity <= 40.0f && (nearDoorOrShelter || distance <= 10.0)) {
            return MonsterType.THRESHOLD_SHADOW;
        }
        if (day <= 4 || distance > 16.0) {
            return MonsterType.FOG_WATCHER;
        }
        return MonsterType.KARADEDELER_SILHOUETTE;
    }

    public static void tickWorld(
            SessionState state,
            long worldTime,
            int blockLight,
            double distanceToMonster,
            boolean lookingAtMonster,
            boolean nearShelterDoor,
            float deltaSeconds
    ) {
        if (state == null || state.endState != EndState.PLAYING) {
            return;
        }

        state.currentDay = Math.max(1, (int) (worldTime / TICKS_PER_DAY) + 1);
        state.activeSoundToPlay = null;

        if (state.soundCooldownRemainingTicks > 0L) {
            state.soundCooldownRemainingTicks--;
        }

        boolean isNight = (worldTime % TICKS_PER_DAY) >= 13000L;
        boolean darkOrFoggy = isNight || blockLight <= MAX_DARK_LIGHT_LEVEL;
        MonsterType activeMonster = chooseMonster(state.currentDay, state.sanity, nearShelterDoor, distanceToMonster);

        float sanityDelta = 0.0f;

        if (darkOrFoggy && distanceToMonster <= activeMonster.range) {
            if (activeMonster.freezesOnGaze && lookingAtMonster) {
                sanityDelta -= (activeMonster.drainPerSec * 0.65f) * deltaSeconds;
            } else {
                sanityDelta -= activeMonster.drainPerSec * deltaSeconds;
            }

            if (state.soundCooldownRemainingTicks == 0L) {
                if (state.sanity <= 35.0f && distanceToMonster <= 14.0) {
                    state.activeSoundToPlay = SOUND_GET_OUT;
                    state.lastAudioCue = "\"This place is ours, get out of here.\" (\"Burası bizim, buradan çık.\")";
                    state.soundCooldownRemainingTicks = 140L;
                    sanityDelta -= 3.5f;
                } else if (distanceToMonster <= 7.0 && isNight) {
                    state.activeSoundToPlay = SOUND_DOOR_BREAK;
                    state.lastAudioCue = "*Hard slam and door breaking sound* (*Kapıya sert darbe ve kırılma sesi*)";
                    state.soundCooldownRemainingTicks = 120L;
                    sanityDelta -= 4.5f;
                } else if (nearShelterDoor) {
                    state.activeSoundToPlay = SOUND_DOOR_TAP;
                    state.lastAudioCue = "*Tap... tap... knocking sound on the door* (*Kapıda tık... tık... tıklama sesi*)";
                    state.soundCooldownRemainingTicks = 100L;
                    sanityDelta -= 2.0f;
                }
            }
        } else if (!darkOrFoggy && blockLight >= 12 && !state.tvOn) {
            sanityDelta += 0.45f * deltaSeconds;
        }

        state.sanity = Math.max(0.0f, Math.min(MAX_SANITY, state.sanity + sanityDelta));
        refreshEndState(state);
    }

    private static void refreshEndState(SessionState state) {
        if (state.sanity <= 0.0f) {
            state.endState = EndState.SANITY_COLLAPSE;
        } else if (state.currentDay > TARGET_DAYS) {
            state.endState = EndState.VICTORY_DAY_15;
        } else {
            state.endState = EndState.PLAYING;
        }
    }

    public static String buildEndScreenText(SessionState state) {
        if (state == null) {
            return "";
        }
        if (state.endState == EndState.SANITY_COLLAPSE) {
            return "BRAIN HEALTH COLLAPSED (%0) (BEYİN SAĞLIĞI ÇÖKTÜ)\n"
                    + String.format(
                            "Reached Day: %d/%d (Ulaşılan Gün: %d/%d) | Tapes Watched: %d/%d (İzlenen Kaset: %d/%d)\n\n",
                            Math.min(state.currentDay, TARGET_DAYS),
                            TARGET_DAYS,
                            Math.min(state.currentDay, TARGET_DAYS),
                            TARGET_DAYS,
                            state.getWatchedTapeCount(),
                            TAPES.length,
                            state.getWatchedTapeCount(),
                            TAPES.length
                    )
                    + EVENT_INFO_1988;
        }
        return "15 DAYS COMPLETED • KARA DEDELER MOD END (15 GÜN TAMAMLANDI • KARA DEDELER MODU SONU)\n"
                + String.format(
                        "Remaining Brain Health: %%%d (Kalan Beyin Sağlığı: %%%d) | Tapes Watched: %d/%d (İzlenen Kaset: %d/%d)\n\n",
                        state.getSanityPercent(),
                        state.getSanityPercent(),
                        state.getWatchedTapeCount(),
                        TAPES.length,
                        state.getWatchedTapeCount(),
                        TAPES.length
                )
                + EVENT_INFO_1988;
    }
}
```

---

## 3. Fabric ve NeoForge Giriş Sınıfları

### `src/fabric/java/com/karadedeler/mod/fabric/KaraDedelerFabricMod.java`
```java
package com.karadedeler.mod.fabric;

import com.karadedeler.mod.KaraDedelerModCore;

public final class KaraDedelerFabricMod {
    private final KaraDedelerModCore.SessionState sessionState = new KaraDedelerModCore.SessionState();

    public void onInitialize() {
        System.out.println("[Fabric] Initialized (Başlatıldı): " + KaraDedelerModCore.MOD_ID);
    }

    public KaraDedelerModCore.SessionState getSessionState() {
        return sessionState;
    }

    public String renderTopLeftHudPreview() {
        int barWidth = sessionState.getSanityBarWidth(140);
        return sessionState.getTopLeftHudText() + " [BAR_PX: " + barWidth + "/140]";
    }
}
```

### `src/neoforge/java/com/karadedeler/mod/neoforge/KaraDedelerNeoForgeMod.java`
```java
package com.karadedeler.mod.neoforge;

import com.karadedeler.mod.KaraDedelerModCore;

public final class KaraDedelerNeoForgeMod {
    private final KaraDedelerModCore.SessionState sessionState = new KaraDedelerModCore.SessionState();

    public KaraDedelerNeoForgeMod() {
        System.out.println("[NeoForge] Initialized (Başlatıldı): " + KaraDedelerModCore.MOD_ID);
    }

    public KaraDedelerModCore.SessionState getSessionState() {
        return sessionState;
    }

    public String renderTopLeftHudPreview() {
        int barWidth = sessionState.getSanityBarWidth(140);
        return sessionState.getTopLeftHudText() + " [BAR_PX: " + barWidth + "/140]";
    }
}
```

---

## 4. Metadata ve Lisans Dosyaları

### `src/main/resources/fabric.mod.json`
```json
{
  "schemaVersion": 1,
  "id": "kara_dedeler",
  "version": "1.0.0",
  "name": "Kara Dedeler (Black Grandfathers)",
  "description": "15-day found-tape horror mod with Brain Health HUD, TV tape playback, door/warning cues, dark silhouettes, and a 1988 legend closing note. (Beyin Sağlığı HUD'u, TV kaset oynatımı, kapı/uyarı sesleri, karanlık silüetler ve 1988 olay notu içeren 15 günlük kayıp kaset korku modu.)",
  "authors": [
    "KaraDedelerModDev"
  ],
  "license": "MIT",
  "environment": "*",
  "entrypoints": {
    "main": [
      "com.karadedeler.mod.fabric.KaraDedelerFabricMod"
    ]
  },
  "depends": {
    "fabricloader": ">=0.16.0",
    "java": ">=21"
  }
}
```

### `src/main/resources/META-INF/neoforge.mods.toml`
```toml
modLoader="javafml"
loaderVersion="[2,)"
license="MIT"

[[mods]]
modId="kara_dedeler"
version="1.0.0"
displayName="Kara Dedeler (Black Grandfathers)"
description='''15-day found-tape horror mod with Brain Health HUD, TV tape playback, door/warning cues, dark silhouettes, and a 1988 legend closing note. (Beyin Sağlığı HUD'u, TV kaset oynatımı, kapı/uyarı sesleri, karanlık silüetler ve 1988 olay notu içeren 15 günlük kayıp kaset korku modu.)'''

[[dependencies.kara_dedeler]]
modId="neoforge"
type="required"
versionRange="[21,)"
ordering="NONE"
side="BOTH"
```

### `LICENSE`
```text
MIT License

Copyright (c) 2026 KaraDedelerModDev

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.
```
/*
 * Source launcher test, outside the shipped classpath. Runs only against the actual staged JAR.
 * Test files are created in a fresh, explicitly isolated private directory.
 */
import com.vatan.core.*;
import com.vatan.engine.*;
import com.vatan.gameplay.HistoricalCodex;
import com.vatan.profile.VatanProfileGuard;
import com.vatan.quiz.HistoricalQuizBank;
import com.vatan.save.SaveData;
import com.vatan.save.SaveManager;
import com.vatan.ui.StoryLocalization;
import com.vatan.ui.UiI18n;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import java.util.regex.Pattern;

public final class VerifyWindowsImage {
    private static final Pattern FORBIDDEN = Pattern.compile(
            "(?iu)(?:\\bch[2-5](?:\\b|_)|\\bchapter[ _]?[2-5]\\b|\\bbölüm [2-5]\\b|\\benver\\b|"
            + "abd[üu]lham|karabek|pamukoğlu|hakk[aâ]r[iİ]|yildiz_palace|yıldız saray|sar[ıi]kam[ıi]ş|"
            + "modern_telgraf|hicaz_tamam|demir_yumruk|sark_fatihi|kafkas_dengesi|şark fatihi|"
            + "gurbuz_cocuklar|sikorsky|hafiye teşkilatı|helipad window|sultan abdul|ch[24]_pivots|turan ordusu)");
    private static final Pattern AUDIO = Pattern.compile(
            "(?i)(?:^voice/|.*\\.mp3$|^(?:javazoom|org/tritonus)/|.*(?:mp3spi|tritonus|jlayer|soundlibs)[/-])");
    private static final Set<String> LANG_KEYS = Set.of("i18n/en_ch1.json", "i18n/en_overlays.json");
    private static void require(boolean ok, String where) {
        if (!ok) throw new IllegalStateException("Package check failed: "+where);
    }
    private static void absent(Runnable runnable, String id) {
        try { runnable.run(); }
        catch (IllegalArgumentException expected) { return; }
        throw new IllegalStateException("Unexpected demo access "+id);
    }
    private static void checkText(String s, String path) {
        var match=FORBIDDEN.matcher(s);
        if (match.find()) throw new IllegalStateException("Demo content leak: "+path+" / "+match.group());
    }

    // Read genuine Java string constants. A byte-pattern search misses modified UTF-8
    // and also treats internal type names and debug information as player-facing text.
    private static void verifyClass(InputStream input, String name) throws IOException {
        try (var in = new DataInputStream(new BufferedInputStream(input))) {
            require(in.readInt()==0xcafebabe,name);
            in.skipNBytes(4);
            String[] utf=new String[in.readUnsignedShort()];
            var literals = new ArrayList<Integer>();
            for(int i=1;i<utf.length;i++) {
                switch(in.readUnsignedByte()) {
                    case 1 -> utf[i]=in.readUTF();
                    case 8 -> literals.add(in.readUnsignedShort());
                    case 7,16,19,20 -> in.skipNBytes(2);
                    case 9,10,11,12,17,18,3,4 -> in.skipNBytes(4);
                    case 5,6 -> { in.skipNBytes(8); i++; }
                    case 15 -> in.skipNBytes(3);
                    default -> throw new IOException("Unknown class constant in "+name);
                }
            }
            for (int i : literals) checkText(utf[i],name);
        }
    }

    private static void inspect(Path path, boolean demo, boolean clean) throws IOException {
        try (JarFile jar=new JarFile(path.toFile())) {
            var names=new HashSet<String>();
            var expectedNarrations = new HashSet<String>();
            if (!clean) {
                for (String key : VatanScore.keys()) {
                    if (key.startsWith("ending:")) {
                        expectedNarrations.add("voice/endings/" + key.substring(7).replace(':', '/') + ".mp3");
                    }
                }
            }
            int voiceCount = 0;
            int classes=0;
            for(JarEntry e:Collections.list(jar.entries())) {
                String n=e.getName();
                if(e.isDirectory()) continue;
                require(names.add(n),"duplicate "+n);
                if (n.toLowerCase(Locale.ROOT).endsWith(".mp3")) {
                    require(expectedNarrations.remove(n)
                            || n.matches("(?:voice/ch[124]/[^/]+|(?:[1-6]/)?Chapter[35]_[^/]+)\\.mp3"), "unexpected audio "+n);
                    voiceCount++;
                }
                if(clean) require(!AUDIO.matcher(n).find(),"non-clean file "+n);
                if(!demo) continue;
                require(!n.startsWith("com/vatan/chapters/") && !n.contains("PeGpuExportPatcher")
                    && !n.contains("VatanCliProbeRunner") && !n.contains("ScreenSurfaceProbe")
                    && !n.contains("HileKonsolu") && !n.contains("Ch3State") && !n.contains("Ch5State"),n);
                if(n.startsWith("com/vatan/") && n.endsWith(".class")) {
                    verifyClass(jar.getInputStream(e),n);
                    classes++;
                }
                if(n.startsWith("art/") || n.startsWith("geo/") || n.startsWith("scenarios/") || n.startsWith("i18n/")) {
                    require(LANG_KEYS.contains(n) || n.equals("scenarios/chapter1_mustafa.json")
                            || n.equals("geo/ottoman_ch1_1553.png") || n.equals("geo/ottoman_dem.bin.gz")
                            || n.matches("art/(?:ch1_b/(?:lala_cafer_portrait|amasya_valley_vignette)\\.png"
                                    + "|(?:chapters/ch1_banner|vatan_keyart|portraits/portrait_(?:anatolian_civilian"
                                    + "|janissary_officer|ottoman_(?:general|poet|statesman)|western_envoy))\\.jpg)"),n);
                    if(n.endsWith(".json")) {
                        try (var stream=jar.getInputStream(e)) {
                            checkText(new String(stream.readAllBytes(),StandardCharsets.UTF_8),n);
                        }
                    }
                }
            }
            require(expectedNarrations.isEmpty(), "missing narration " + expectedNarrations);
            require(voiceCount == (clean ? 0 : 546), "voice count " + voiceCount);
            require(names.contains("META-INF/THIRD_PARTY_NOTICES.txt"),"notices");
            require(names.contains("com/vatan/ui/fx/VatanFxApplication.class"),"FX entry");
            require(names.contains("org/fusesource/jansi/AnsiConsole.class"),"Jansi");
            System.out.printf(Locale.ROOT,"JAR_OK entries=%d demoClassesScanned=%d clean=%b%n",names.size(),classes,clean);
        }
    }

    private static void testSaves(Path root, boolean demo) throws Exception {
        Path dir=Files.createDirectory(root.resolve("boundary"));
        var sm=new SaveManager(dir.resolve("saves"));
        var data=new SaveData();
        data.setChapterId("ch1");
        data.setChapterTitle("Ch1");
        data.setCurrentQuestionIndex(1);
        data.setScenarioState(new ScenarioState());
        sm.kaydet("one",data);
        sm.saveCheckpoint("ch1","node",data);
        require(sm.yukle("one").isPresent() && sm.loadCheckpoint("ch1","node").isPresent(),"read own slot");
        if(!demo) return;
        for(String id:List.of("ch2","ch3","ch4","ch5")) {
            require(!GameVersion.allowsChapter(id) && ScenarioRegistry.resourceFor(id).isEmpty(),id);
            absent(()->ScenarioRegistry.load(id),id);
            data.setChapterId(id);
            absent(()->sm.kaydet("injected",data),id);
            byte[] bytes=new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsBytes(data);
            Path slot=sm.slotPath("foreign");
            Files.write(slot,bytes);
            Files.write(sm.checkpointPath("ch1","node"),bytes);
            require(sm.yukle("foreign").isEmpty() && !sm.sil("foreign") && sm.slotlariListele().size()==1,id);
            require(sm.loadCheckpoint("ch1","node").isEmpty() && sm.loadCheckpoint(id,"node").isEmpty(),id);
            require(Arrays.equals(bytes,Files.readAllBytes(slot)),"protected "+id);
        }
    }

    public static void main(String[] args) throws Exception {
        if(args.length!=6) throw new IllegalArgumentException("jar profile version channel sha buildId");
        VatanProfileGuard.assertIsolatedNow();
        Path root=VatanProfileGuard.resolveVatanDir();
        Files.createDirectories(root);
        Path path=Path.of(args[0]).toRealPath();
        require(Files.isSameFile(path,Path.of(GameVersion.class.getProtectionDomain().getCodeSource()
                .getLocation().toURI())),"unexpected classpath");
        boolean demo=args[1].equals("Demo"), clean=demo || args[1].equals("CommercialClean");
        require(GameVersion.profile().equals(args[1]) && GameVersion.version().equals(args[2])
                && GameVersion.channel().equals(args[3]) && GameVersion.gitSha().equals(args[4])
                && GameVersion.BUILD_ID.equals(args[5]) && GameVersion.isDemoBuild()==demo,GameVersion.displayTag());
        require(MuzikKutusu.isCommercialCleanBuild()==clean,"audio profile");
        if(clean) {
            DevAccessPolicy.registerCliArgs(new String[]{"--dev","--cheats","--release=false"});
            require(DevAccessPolicy.isReleaseProfile() && !DevAccessPolicy.isCliCheatAllowed()
                    && !DevAccessPolicy.isDevProbeCliAllowed()
                    && !DevAccessPolicy.isDevToolsAllowed(DevAccessPolicy.isReleaseProfile(),true),"developer tools");
        }
        inspect(path,demo,clean);
        Set<String> score = Set.of(VatanScore.keys());
        require(score.size() == (demo ? 16 : 80), "score cue count");
        require(score.stream().filter(k -> k.startsWith("ending:")).count() == (demo ? 6 : 47), "finale music");
        for (int i = 0; i <= (demo ? 1 : 5); i++) {
            String group = i == 0 ? "menu" : "ch" + i;
            List<String> tracks = OriginalAmbientAudio.getPlaylistFor(group);
            require(tracks.size() == (i == 0 ? 3 : 4) && group.equals(tracks.getFirst())
                    && Set.copyOf(tracks).size() == tracks.size() && score.containsAll(tracks)
                    && tracks.stream().skip(1).allMatch(k -> k.startsWith(group + ":")), "playlist " + group);
        }
        if (demo) require(score.stream().noneMatch(k -> k.startsWith("route:") ||
                k.startsWith("ending:") && !k.startsWith("ending:ch1:") ||
                k.matches("ch[2-5](?::.*)?")), "demo music scope");
        for (String key : score) {
            var cue = new VatanScore(key);
            require(cue.loopFrames() > 0, "empty cue "+key);
        }
        var expected=demo ? Set.of("ch1") : Set.of("ch1","ch2","ch4");
        require(ScenarioRegistry.allResources().keySet().equals(expected),"registry");
        require(ChapterMetadataCatalog.all().size()==(demo ? 1 : 5),"menu");
        for(String lang:List.of("tr","en")) {
            UiI18n.setLanguage(lang);
            require(UiI18n.demoRibbon().contains("277"),"full edition count");
            var quiz=HistoricalQuizBank.allQuestions();
            require(quiz.size()==(demo ? 5 : 25),lang+" quiz count");
            if(demo) {
                require(quiz.stream().allMatch(q->"ch1".equals(q.chapterId())),"quiz chapter");
                require(!HistoricalCodex.all().isEmpty()
                    && HistoricalCodex.all().stream().allMatch(e->"ch1".equals(e.chapterId())),"codex");
            }
            for(var id:expected) {
                var scenario=ScenarioRegistry.load(id);
                require(scenario.getId().equals(id) && scenario.getEvents().size()==65,id);
                for(var ev:scenario.getEvents())
                    require(StoryLocalization.translateEventForced(id,ev.getId())!=null,"EN "+ev.getId());
            }
        }
        testSaves(root,demo);
        System.out.println("STAGED_PRODUCT_OK "+GameVersion.displayTag()+" chapters="+ChapterMetadataCatalog.all().size());
    }
}

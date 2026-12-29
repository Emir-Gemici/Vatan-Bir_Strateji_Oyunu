/*
 * Windows, JDK 21. Assemble the Chapter 1 application from the same production sources.
 * Run only on an isolated staging copy, after the ordinary commercial-clean build and tests.
 * The compiler sees only an allowlisted resource/dependency JAR, never the full game classes.
 * A source layout change or a missing dependency stops packaging.
 */
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sun.source.tree.*;
import com.sun.source.util.*;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;

import java.util.stream.Collectors;


public final class ChapterOneImage {
    private static final Set<String> ART = Set.of(
            "art/ch1_b/lala_cafer_portrait.png", "art/ch1_b/amasya_valley_vignette.png",
            "art/chapters/ch1_banner.jpg", "art/vatan_keyart.jpg",
            "art/portraits/portrait_anatolian_civilian.jpg", "art/portraits/portrait_janissary_officer.jpg",
            "art/portraits/portrait_ottoman_general.jpg", "art/portraits/portrait_ottoman_poet.jpg",
            "art/portraits/portrait_ottoman_statesman.jpg", "art/portraits/portrait_western_envoy.jpg");
    private static final Set<String> ASSETS = Set.of(
            "geo/ottoman_ch1_1553.png", "geo/ottoman_dem.bin.gz",
            "scenarios/chapter1_mustafa.json", "i18n/en_ch1.json", "i18n/en_overlays.json",
            "META-INF/vatan-build.properties", "META-INF/THIRD_PARTY_NOTICES.txt", "styles/vatan-theme.css");
    private static final Set<String> OMIT = Set.of("VatanCliProbeRunner.java", "ScreenSurfaceProbe.java",
            "HileKonsolu.java", "PeGpuExportPatcher.java",
            "VatanScoreCh2.java", "VatanScoreCh3.java", "VatanScoreCh4.java", "VatanScoreCh5.java");
    private static final Set<String> NON_CH1_THEMES = Set.of("YILDIZ_PALACE", "ENVER_WAR",
            "INDEPENDENCE_EAST", "HAKKARI_NIGHT");
    private static final String BUILD = "META-INF/vatan-build.properties";
    private static final ObjectMapper JSON = new ObjectMapper();

    private static byte[] chapterOneOverlays(byte[] input) throws IOException {
        ObjectNode all = (ObjectNode) JSON.readTree(input);
        ObjectNode copy = JSON.createObjectNode();
        for (String section : List.of("historicalSummaries", "closingTributes", "negotiation", "atlasNotes", "displayTerms")) {
            ObjectNode node = copy.putObject(section);
            all.path(section).fields().forEachRemaining(entry -> {
                String k = entry.getKey();
                boolean include = switch (section) {
                    case "displayTerms" -> Set.of("Yeniçeri Ocağı", "Bosnalı Ahmed Paşa", "Janissary Çorbacı",
                            "Padişah / Saray", "Amasya Sancağı", "Yeniçeri Çorbacısı", "Sadrazam Rüstem Paşa",
                            "Şehzade Mustafa", "Istanbul", "Anadolu", "Akdeniz", "Balkanlar", "Suriye").contains(k);
                    case "atlasNotes" -> Set.of("Manisa", "Amasya", "Konya", "Istanbul").contains(k);
                    default -> k.equals("ch1") || k.startsWith("ch1_");
                };
                if (include) node.set(k, entry.getValue());
            });
        }
        return JSON.writeValueAsBytes(copy);
    }

    private static void put(JarOutputStream out, String name, byte[] bytes) throws IOException {
        JarEntry entry = new JarEntry(name);
        entry.setTime(0);
        out.putNextEntry(entry);
        out.write(bytes);
        out.closeEntry();
    }

    private static void dependencies(Path source, Path dest) throws IOException {
        Set<String> required = new HashSet<>(ASSETS);
        required.addAll(ART);
        try (JarFile zip = new JarFile(source.toFile());
             JarOutputStream out = new JarOutputStream(Files.newOutputStream(dest, StandardOpenOption.CREATE_NEW))) {
            for (JarEntry entry : Collections.list(zip.entries())) {
                String name = entry.getName();
                if (entry.isDirectory() || name.startsWith("com/vatan/") || name.startsWith("META-INF/maven/com.vatan/")) continue;
                if (name.endsWith(".mp3") || name.startsWith("voice/") || name.startsWith("javazoom/")
                        || name.startsWith("org/tritonus/")) throw new IOException("Non-clean source " + name);
                if (!required.remove(name) && !(name.startsWith("com/") || name.startsWith("org/")
                        || name.startsWith("javafx/") || name.startsWith("windows/") || name.startsWith("META-INF/")
                        || (!name.contains("/") && name.endsWith(".dll")))) continue;
                byte[] data;
                try (var in = zip.getInputStream(entry)) { data = in.readAllBytes(); }
                if (name.equals(BUILD)) {
                    Properties properties = new Properties();
                    properties.load(new ByteArrayInputStream(data));
                    if (!"true".equals(properties.getProperty("commercial.clean"))) throw new IOException("Not commercial-clean");
                    properties.setProperty("demo.build", "true");
                    properties.setProperty("build.profile", "Demo");
                    ByteArrayOutputStream buf = new ByteArrayOutputStream();
                    properties.store(buf, "VATAN Chapter 1");
                    data = buf.toByteArray();
                }
                if (name.equals("i18n/en_overlays.json")) data = chapterOneOverlays(data);
                if (name.equals("scenarios/chapter1_mustafa.json")) {
                    ObjectNode story = (ObjectNode) JSON.readTree(data);
                    story.remove(List.of("backgroundMusic","routeMusic"));
                    for (var event : story.withArray("events")) ((ObjectNode)event).remove("audio");
                    data = JSON.writeValueAsBytes(story);
                }
                put(out, name, data);
            }
        }
        if (!required.isEmpty()) throw new IOException("Demo source assets missing " + required);
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 3) throw new IllegalArgumentException("full-clean.jar output.jar fresh-work-dir");
        Path source = Path.of(args[0]).toRealPath(), result = Path.of(args[1]).toAbsolutePath();
        Path stage = Files.createDirectory(Path.of(args[2]).toAbsolutePath());
        Path deps = stage.resolve("dependencies.jar");
        Path base = Path.of("src/main/java").toRealPath();
        Path src = Files.createDirectory(stage.resolve("sources")), out = Files.createDirectory(stage.resolve("classes"));
        dependencies(source, deps);
        List<Path> inputs;
        try (var paths = Files.walk(base.resolve("com/vatan"))) {
            inputs = paths.filter(p -> p.toString().endsWith(".java") && !p.startsWith(base.resolve("com/vatan/chapters"))
                    && !OMIT.contains(p.getFileName().toString())).sorted().toList();
        }
        JavaCompiler compiler = Objects.requireNonNull(ToolProvider.getSystemJavaCompiler(), "JDK 21 required");
        try (var fm = compiler.getStandardFileManager(null, Locale.ROOT, StandardCharsets.UTF_8)) {
            var task = (JavacTask) compiler.getTask(null, fm, null, List.of("-proc:none"), null, fm.getJavaFileObjectsFromPaths(inputs));
            SourcePositions pos = Trees.instance(task).getSourcePositions();
            for (var unit : task.parse()) {
                Path original = Path.of(unit.getSourceFile().toUri());
                Path generated = src.resolve(base.relativize(original));
                Files.createDirectories(generated.getParent());
                String text = unit.getSourceFile().getCharContent(true).toString();
                var projection = new Projection(original.getFileName().toString().replace(".java", ""), text, unit, pos);
                projection.scan(unit, null);
                Files.writeString(generated, projection.render(), StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            }
            var generated = inputs.stream().map(p -> src.resolve(base.relativize(p))).toList();
            var flags = List.of("--release","21","-proc:none","-g:none","-encoding","UTF-8",
                    "-classpath",deps.toString(),"-d",out.toString());
            if (!compiler.getTask(null, fm, null, flags, null, fm.getJavaFileObjectsFromPaths(generated)).call()) {
                throw new IOException("Chapter 1 compilation failed, refusing to package full game");
            }
        }
        try (var input = new JarFile(deps.toFile());
             var output = new JarOutputStream(Files.newOutputStream(result, StandardOpenOption.CREATE_NEW));
             var files = Files.walk(out)) {
            for (var ent : Collections.list(input.entries())) {
                try (var in = input.getInputStream(ent)) { put(output, ent.getName(), in.readAllBytes()); }
            }
            for (Path file : files.filter(Files::isRegularFile).sorted().toList()) {
                put(output, out.relativize(file).toString().replace('\\','/'), Files.readAllBytes(file));
            }
        }
        System.out.println("CHAPTER_ONE_ONLY compiled " + inputs.size() + " shared units");
    }

    /** Remove whole declarations and alternatives before javac resolves references. */
    private static final class Projection extends TreeScanner<Void,Void> {
        private final String type;
        private final String text;
        private final CompilationUnitTree unit;
        private final SourcePositions pos;
        private final TreeMap<Integer, Edit> edits = new TreeMap<>(Comparator.reverseOrder());
        private record Edit(int end, String value) {}

        Projection(String type, String text, CompilationUnitTree unit, SourcePositions pos) {
            this.type = type;
            this.text = text;
            this.unit = unit;
            this.pos = pos;
        }

        private int start(Tree tree) { return Math.toIntExact(pos.getStartPosition(unit, tree)); }
        private int end(Tree tree) { return Math.toIntExact(pos.getEndPosition(unit, tree)); }
        private String raw(Tree tree) { return text.substring(start(tree),end(tree)); }
        private void replace(int start, int end, String value) {
            if (start < 0 || start > end || edits.putIfAbsent(start, new Edit(end, value)) != null)
                throw new IllegalStateException(type + " invalid demo projection " + start);
        }
        private Void replace(Tree t,String value) { replace(start(t),end(t),value); return null; }
        private Void drop(Tree t) { return replace(t,""); }

        String render() {
            var result = new StringBuilder(text);
            int limit = text.length();
            for (var change : edits.entrySet()) {
                Edit edit = change.getValue();
                if (edit.end > limit) throw new IllegalStateException(type + " overlapping source selection");
                result.replace(change.getKey(), edit.end, edit.value);
                limit = change.getKey();
            }
            return result.toString();
        }

        @Override public Void visitImport(ImportTree n,Void v) {
            String name = n.getQualifiedIdentifier().toString();
            if (name.startsWith("com.vatan.chapters.") || OMIT.contains(name.substring(name.lastIndexOf('.')+1)+".java")) return drop(n);
            return super.visitImport(n,v);
        }

        @Override public Void visitClass(ClassTree n, Void v) {
            if (type.equals("SaveData") && n.getSimpleName().toString().matches("Ch[35]State")) return drop(n);
            return super.visitClass(n,v);
        }

        @Override public Void visitMethod(MethodTree n,Void v) {
            String name=n.getName().toString();
            if (type.equals("VatanScore") && name.equals("banks"))
                return replace(n.getBody(), "{return List.of(new VatanScoreCh1());}");
            if (name.matches("(?i)(chapter[35]|ch[35]|runChapter[35]|parseCh[35]|saveCh[35]|deriveCh[35]|buildCh[35]|showCh[35]|startGq[12]|startGy|applyToCh[35]|localizeCh[35]|updateCh[35]|formatCh[35]|getCh[35]State|setCh[35]State).*"))
                return drop(n);
            if (name.matches("changeCh[35]|isCh5StatusDumpLine")) return drop(n);
            if (type.equals("HeraldryCanvas") && name.matches("draw(YildizEmblem|CrossedSabers|ShieldAndStar|MountainBadge)")) return drop(n);
            if (type.equals("TerrainMeshBuilder") && name.equals("hakkariHeight")) return drop(n);
            if (name.matches("build(LateOttomanKonak|WarfrontTabya|EasternBasaltFortress|HakkariOutpost)")) return drop(n);
            if (type.equals("Historical3DAssetBuilder") && name.equals("isCoastalHub"))
                return replace(n.getBody(),"{return \"istanbul\".equalsIgnoreCase(key) || \"trabzon\".equalsIgnoreCase(key);}");
            if (type.equals("MuzikKutusu") && name.equals("isVoiceResource")) return replace(n.getBody(),"{return false;}");
            if (type.equals("RegionFocusDetector") && name.equals("detect")) {
                String body=raw(n.getBody());
                int a=body.indexOf("if (profile ==");
                int b=body.indexOf("for (Map.Entry");
                if (a<0 || b<=a) throw new IllegalStateException("Map focus boundary");
                return replace(n.getBody(),body.substring(0,a)+"""
                        if (containsAnyWord(combined,"akoyuk","eregli")) return "Konya";
                        if (containsAnyWord(combined,"payitaht","ayasofya","topkapi","bogaz","bogazici")) return "Istanbul";
                        if (containsAnyWord(combined,"rumeli")) return "Balkanlar";
                        if (containsAnyWord(combined,"sam","halep")) return "Suriye";
                        """+body.substring(b));
            }
            if (type.equals("BitisEkrani")) {
                if (name.matches("Chapter[24]Bitis")) return drop(n);
                if (name.equals("EmegiGecenlerBitis")) return replace(n.getBody(),
                        "{System.out.println(com.vatan.ui.fx.ModalOverlayController.creditsContent(com.vatan.ui.UiI18n.isEnglish()).body());}");
            }
            if (type.equals("EndingEpilogueCatalog") && name.equals("forEnding")) {
                for (StatementTree s : n.getBody().getStatements()) {
                    if (s instanceof IfTree it && raw(it.getCondition()).contains("\"ch1\"")) {
                        replace(start(it),end(n.getBody())-1,raw(it.getThenStatement())+"\n");
                        return null;
                    }
                }
                throw new IllegalStateException("No Ch1 epilogue");
            }
            if (type.equals("AdvisorCouncil") && name.equals("classicRouteGuidance"))
                return replace(n.getBody(),"{return \"\";}");
            if (type.equals("WorldDecisionVisualState")) {
                if (name.matches("ch[24].*")) return drop(n);
                if (name.equals("visualKey")) return replace(n.getBody(),
                        "{return chapterId + \"|\" + amasyaSupplyVisual().name();}");
            }
            if (type.equals("VatanFxApplication")) {
                if (Set.of("showScenarioCheatModal","makeCheatSpinner","commitSpinner","trackBranch").contains(name)) return drop(n);
                if (Set.of("startPerfProbe","saveSnapshot","writeCaptureMetadata","resolveRealGitSha",
                        "runClassicRandomEventFx","showClassicRandomEventModal","startClassicRun").contains(name)) return drop(n);
                if (name.equals("start")) {
                    String body = raw(n.getBody());
                    int probes = body.indexOf("boolean probeAllowed =");
                    int idle = body.indexOf("PauseTransition menuPause =");
                    int last = body.indexOf("menuPause.play();", idle);
                    if (probes < 0 || idle < probes || last < idle) throw new IllegalStateException("Review startup boundary");
                    replace(start(n.getBody())+probes,end(n.getBody())-1,body.substring(idle,last+"menuPause.play();".length())+"\n");
                    return null;
                }
            }
            if (type.equals("ClassicTerminal") && name.equals("turn60Report")) return replace(n.getBody(), "{return text;}");
            if (type.equals("ClassicRandomEventFormatter") && Set.of("format","prettifyHeadline","inferPositiveTone").contains(name)) return drop(n);
            if (type.equals("ClassicNarrativeOverlay")) {
                if (name.equals("agendasFor")) return replace(n.getBody(),"{return List.of();}");
                if (name.equals("echoForTurn")) return replace(n.getBody(),"{return Optional.empty();}");
            }
            if (type.equals("StoryLocalization") && name.equals("localizeClassicEventPrompt"))
                return replace(n.getBody(),"{return new ClassicPromptLocalization(null,null,rawText,rawChoices);}");
            if (type.equals("Vatan") && name.equals("bolumSecimMenusu")) {
                return replace(n.getBody(),"""
                        {
                          System.out.println(ChapterMetadataCatalog.cliChapterLine("ch1",1,UiI18n.isEnglish()));
                          System.out.println(UiI18n.t("[0] Geri","[0] Back"));
                          if (input.secimAl(0,1)==1) senaryoOynat("ch1",input,saveManager,null);
                        }
                        """);
            }
            return super.visitMethod(n,v);
        }

        private boolean otherChapter(String s) {
            return s.matches("(?s).*\"ch[2-5](?:_[^\"]*)?\".*");
        }

        @Override public Void visitVariable(VariableTree n,Void v) {
            String name=n.getName().toString();
            if (type.equals("OriginalAmbientAudio") && name.matches("CH[2-5]_PLAYLIST")) return drop(n);
            if (type.equals("Historical3DAssetBuilder") && name.matches("IRONCLAD|SUPPLY_SHIP")) {
                int last=end(n);
                replace(start(n),last+(text.charAt(last)==','?1:0),"");
                return null;
            }
            if (type.equals("LivingWorldSceneBuilder") && name.equals("primaryKind"))
                return replace(n.getInitializer(),"Historical3DAssetBuilder.ShipKind.GALLEY");
            if (type.equals("EndingDecisionSummary") && name.matches("CH[24]_PIVOTS")) return drop(n);
            if (name.startsWith("HAKKARI_") || name.endsWith("_HAKKARI")) return drop(n);
            if (name.equals("easternSnowHubs")) return replace(n.getInitializer(),"java.util.Set.of()");
            if (type.equals("WarMap3DView") && name.equals("railPairs")) return replace(n.getInitializer(),"new String[0][]");
            if (type.equals("WarMap3DView") && name.equals("stonePairs"))
                return replace(n.getInitializer(),"""
                        new String[][]{{"Istanbul","Ankara"},{"Ankara","Amasya"},{"Amasya","Erzurum"},
                            {"Ankara","Konya"},{"Konya","Suriye"},{"Istanbul","Manisa"}}
                        """);
            if ((type.equals("Achievement") && (name.matches("CH[2-5]_COMPLETE") || name.equals("ALL_CHAPTERS")))
                    || (type.equals("EraTheme") && NON_CH1_THEMES.contains(name))) {
                int comma=end(n);
                if (text.charAt(comma)==',') comma++;
                replace(start(n),comma,"");
                return null;
            }
            if (type.equals("VatanFxApplication") && Set.of("activeCheatAction","miCheat","extendedCb").contains(name)) return drop(n);
            if (type.equals("ModalOverlayController") && name.equals("body") && raw(n).contains("Pamukoğlu")) {
                String init=raw(n.getInitializer());
                int enStart=init.indexOf("\"Voice Cast"), enEnd=init.indexOf("\"Geographic Data");
                if (enStart>=0 && enEnd>enStart) init=init.substring(0,enStart)+init.substring(enEnd);
                int trStart=init.indexOf("\"Seslendirme"), trEnd=init.indexOf("\"Coğrafi");
                if (trStart>=0 && trEnd>trStart) init=init.substring(0,trStart)+init.substring(trEnd);
                return replace(n.getInitializer(),init);
            }
            if (type.equals("SaveData") && name.matches("ch[35]State")) return drop(n);
            if (type.equals("ClassicNarrativeOverlay") && name.matches("CH[35]_.*")) return drop(n);
            if (type.equals("FlowchartModel") && name.equals("CH5_ENDINGS")) return drop(n);
            if (type.equals("ChapterMetadataCatalog")) {
                // These two totals describe the full edition in the demo ribbon.
                if (name.equals("BY_ID")) return replace(n.getInitializer(),"Map.of(\"ch1\",ALL_CHAPTERS.getFirst())");
                if (name.equals("APPROVED_EN_EXCEPTIONS")) return replace(n.getInitializer(),"List.of()");
            }
            if (type.equals("VatanFxApplication") && name.equals("lead") && raw(n).contains("Chapter 5")) {
                return replace(n.getInitializer(),"new Label(UiI18n.t(\"Şehzade Mustafa’nın hikâyesi tamamlandı. Kararlarını haritada izleyebilir, farklı bir yol deneyebilirsin.\","
                        + "\"Your chapter as Prince Mustafa is complete. Review your choices on the map or try a different path.\"))");
            }
            if (type.equals("ScenarioEngine") && name.equals("hileKonsolu")) return drop(n);
            return super.visitVariable(n,v);
        }

        @Override public Void visitSwitch(SwitchTree n,Void v) {
            if (type.equals("Vatan") && n.getExpression().toString().contains("veri.getChapterId()")) {
                return replace(n,"if (\"ch1\".equals(veri.getChapterId())) senaryoOynat(\"ch1\",input,saveManager,veri);");
            }
            return super.visitSwitch(n,v);
        }

        @Override public Void visitCase(CaseTree n,Void v) {
            var expressions=n.getExpressions();
            if (type.equals("Historical3DAssetBuilder") && expressions.stream().anyMatch(e->raw(e).matches("IRONCLAD|SUPPLY_SHIP")))
                return drop(n);
            if (expressions.isEmpty() && type.equals("EraDispatchChallengeEngine") && raw(n).contains("new Challenge(\"ch5\""))
                return replace(n,"default -> throw new IllegalArgumentException(\"Chapter unavailable\");");
            var keep=expressions.stream().map(this::raw).filter(s->!otherChapter(s) && !NON_CH1_THEMES.contains(s)).toList();
            if (keep.size()!=expressions.size()) {
                if (keep.isEmpty()) return drop(n);
                replace(start(expressions.getFirst()),end(expressions.getLast()),String.join(", ",keep));
            }
            return super.visitCase(n,v);
        }

        @Override public Void visitIf(IfTree n,Void v) {
            String c=raw(n.getCondition());
            if (type.equals("VatanFxApplication") && c.contains("place.commandHq()") && raw(n).contains("Independence Headquarters")) {
                var first=(IfTree)((BlockTree)n.getThenStatement()).getStatements().getFirst();
                return replace(n,"if "+c+" "+raw(first.getThenStatement()));
            }
            if (c.equals("(!com.vatan.core.GameVersion.isDemoBuild())")
                    || (type.equals("OriginalAmbientAudio") && c.equals("(norm.startsWith(\"route:\"))"))
                    || c.startsWith("(isCh5StatusDumpLine(") || c.startsWith("(eraId == 5 && searchlightMesh")
                    || (type.equals("PortraitLibrary") && (c.contains("\"hafiye\"") || c.contains("\"talat\"")))
                    || (type.equals("RegionFocusDetector") && c.contains("\"kars\""))
                    || (type.equals("MuzikKutusu") && c.contains("\"chapter3_\""))
                    || c.matches("\\(\\w+ == [\\w.]+HAKKARI_MOUNTAINS\\)")
                    || (type.equals("VatanFxApplication") && c.equals("(devMode)"))
                    || (type.equals("CharacterPsychologyEngine") && otherChapter(c))
                    || (type.equals("ProfileManager") && c.contains("Achievement.ALL_CHAPTERS"))
                    || (type.equals("ScenarioEngine") && c.contains("DevAccessPolicy.isCliCheatAllowed"))
                    || (otherChapter(c) && !c.contains("\"ch1\"") && !c.contains("!")
                       && (c.matches("(?s)\\(+\\s*\"ch[2345]\"\\.equals.*") || c.matches("(?s)\\(\\w+\\.equals\\(\"ch[2345]\"\\)\\)")))) {
                if (n.getElseStatement()==null) return replace(n,"{}");
                replace(start(n),start(n.getElseStatement()),"");
                scan(n.getElseStatement(), v);
                return null;
            }
            return super.visitIf(n,v);
        }

        @Override public Void visitExpressionStatement(ExpressionStatementTree n,Void v) {
            String s=raw(n);
            if (type.equals("VatanFxApplication")) {
                if (s.startsWith("activeCheatAction =") || s.startsWith("miCheat.") || s.startsWith("extendedCb.")) return drop(n);
                if (s.contains("timerCb, extendedCb,")) return replace(n,s.replace("timerCb, extendedCb,","timerCb,"));
            }
            if (s.startsWith("HAKKARI_COORDS =") || s.startsWith("HAKKARI_PLACES =")) return drop(n);
            if (type.equals("HistoricalGazetteer")) {
                if (s.startsWith("h.put(")) return drop(n);
                if (s.startsWith("o.put(")) {
                    String id=s.split("\"",3)[1];
                    if (!Set.of("Manisa","Amasya","Konya","Istanbul","Anadolu","Akdeniz","Balkanlar",
                            "Trabzon","Erzurum","Van","Suriye","Ankara").contains(id)) return drop(n);
                    String note = switch(id) {
                        case "Istanbul" -> "Osmanlı payitahtı. Boğazlar ve Topkapı Sarayı.";
                        case "Trabzon" -> "Karadeniz’in kilit limanı.";
                        case "Erzurum" -> "Doğu Anadolu’nun kalesi.";
                        case "Ankara" -> "İç Anadolu’da bozkır kalesi.";
                        case "Balkanlar" -> "İmparatorluğun batı siperi.";
                        case "Suriye" -> "Şam ve Halep hattı.";
                        default -> null;
                    };
                    if (note!=null) {
                        var call=(MethodInvocationTree)n.getExpression();
                        var place=(NewClassTree)call.getArguments().getLast();
                        return replace(place.getArguments().getLast(),"\""+note+"\"");
                    }
                }
            }
            if (type.equals("CharacterPsychologyEngine") && s.startsWith("put(m, new CharacterProfile(") && !s.contains("\"ch1\"")) return drop(n);
            if (type.equals("VatanFxApplication") && s.startsWith("cards.add(createChapterCard(\"ch") && !s.startsWith("cards.add(createChapterCard(\"ch1\"")) return drop(n);
            return super.visitExpressionStatement(n,v);
        }

        // Only the general terrain branch is relevant to the Ottoman map. Keep the
        // original expressions from the source shader instead of an independent copy.
        @Override public Void visitLiteral(LiteralTree n,Void v) {
            if (!type.equals("LivingWorldShaders") || !(n.getValue() instanceof String shader)
                    || !shader.contains("uniform int") || !shader.contains("uEraId")) return super.visitLiteral(n,v);
            String s=raw(n).replaceAll("(?m)^\\h*//.*$","");
            // The particle and foliage vertex shaders now use the same snow mask.
            // They have no terrain palette. Keep the rejection of unknown era branches.
            if (shader.contains("snowCoverage(ground,") && !shader.contains("computeProceduralBiome(")) {
                String fixed = s.replace(", uEraId, uHighSnow)", ", 1, uHighSnow)")
                        .replace("uniform int uEraId;", "");
                if (fixed.contains("uEraId")) throw new IllegalStateException("Review snow shader branches");
                return replace(n, fixed);
            }
            for (String key : List.of("lowland","steppe","rockCol","snowCol")) {
                int begin=s.indexOf("vec3 "+key+" = ");
                int stop=s.indexOf(";",begin);
                if (begin<0 || stop<=begin) throw new IllegalStateException("Shader palette "+key);
                String statement=s.substring(begin,stop);
                String value=statement.substring(statement.lastIndexOf(':')+1).trim();
                if (!key.equals("snowCol")) value=value.substring(0,value.length()-1);
                s=s.substring(0,begin)+"vec3 "+key+" = "+value+s.substring(stop);
            }
            s=s.replaceAll("(?s)if \\(uEraId == 4 && uSnowIntensity > 0\\.0\\) \\{[^{}]*}\\s*(?:else if \\(uEraId == 5\\) \\{[^{}]*}\\s*)?else \\{","{")
               .replaceAll("(?s)if \\(uEraId == 4 && uSnowIntensity > 0\\.0\\) \\{[^{}]*}","")
               .replaceAll("(?s)if \\(uEraId == 5 && uMaterialMode == 1\\) \\{[^{}]*}","")
               .replaceAll("(?m)\\(uEraId != 5\\) \\? ((?:\\(1\\.0 - )?smoothstep.*) : 0\\.0;","$1;")
               .replace(" && uEraId != 4","").replace(" && uEraId != 5","")
               .replace("(uEraId == 4 ? windExposure * 0.06 : 0.0)","0.0")
               .replace("(uEraId == 5 ? 0.09 : 0.19)","0.19")
               .replace("(uEraId == 5 ? 0.22 : 0.09)","0.09");
            if(s.contains("uEraId ==") || s.contains("uEraId !=")) throw new IllegalStateException("Review shader branches");
            return replace(n,s);
        }

        @Override public Void visitBinary(BinaryTree n,Void v) {
            if (raw(n.getRightOperand()).endsWith(".HAKKARI_MOUNTAINS")) {
                if (n.getKind()==Tree.Kind.EQUAL_TO) return replace(n,"false");
                if (n.getKind()==Tree.Kind.NOT_EQUAL_TO) return replace(n,"true");
            }
            return super.visitBinary(n,v);
        }

        @Override public Void visitConditionalExpression(ConditionalExpressionTree n,Void v) {
            String condition=raw(n.getCondition());
            if (type.equals("VatanFxApplication") && condition.equals("\"ch1\".equals(activeChapterId)"))
                return replace(n,raw(n.getTrueExpression()));
            if (condition.endsWith(".HAKKARI_MOUNTAINS") || condition.matches("isCh[2345]")
                    || (condition.startsWith("\"ch") && otherChapter(condition))) {
                replace(start(n),start(n.getFalseExpression()),"");
                scan(n.getFalseExpression(),v);
                return null;
            }
            if (type.equals("SaveManager") && raw(n).contains("getCh3State()")) return replace(n,"\"\"");
            return super.visitConditionalExpression(n,v);
        }

        @Override public Void visitMethodInvocation(MethodInvocationTree n,Void v) {
            String method=n.getMethodSelect().toString();
            if (type.equals("VatanFxApplication") && method.equals("key.contains") && raw(n).contains("\"pkk\"")) return replace(n,"false");
            if (method.equals("Map.ofEntries") && (type.equals("FlowchartModel") || type.equals("RouteLabelCatalog"))) {
                var names = Set.of("SADAKAT","DIPLOMASI","ISLAHAT_ITTIHADI","TAHT_YURUYUSU",
                        "ocak_sadakat_emri","gizli_ocak_agi","divan_ittifaki","sahte_mektup_bozuldu","cihangir_sahit");
                String keep=n.getArguments().stream().map(this::raw)
                        .filter(s->names.stream().anyMatch(k->s.startsWith("Map.entry(\""+k+"\"")))
                        .collect(Collectors.joining(",\n"));
                if (keep.isBlank()) throw new IllegalStateException("Missing Ch1 labels "+type);
                return replace(n,"Map.ofEntries("+keep+")");
            }
            if ((method.endsWith(".equals") || method.endsWith(".equalsIgnoreCase")) && otherChapter(raw(n))) return replace(n,"false");
            if (method.equals("frameDecision.ch3FrontSmokeIntensity") || method.equals("frameDecision.ch5AlertLevel"))
                return replace(n,"0.0f");
            if (method.equals("List.of") && !n.getArguments().isEmpty()) {
                List<String> args=n.getArguments().stream().map(this::raw).toList();
                if (args.getFirst().matches("(?s)new (?:ChapterMeta|CodexEntry|QuizQuestion)\\(.*")) {
                    String keep=args.stream().filter(a->a.contains("\"ch1\"")).collect(Collectors.joining(",\n"));
                    if (keep.isEmpty()) throw new IllegalStateException("No Ch1 entries in "+type);
                    return replace(n,"List.of("+keep+")");
                }
                if (args.contains("\"ch1\"") && args.contains("\"ch2\"")) return replace(n,"List.of(\"ch1\")");
            }
            return super.visitMethodInvocation(n,v);
        }

        @Override public Void visitNewArray(NewArrayTree n,Void v) {
            if (n.getInitializers()!=null && !n.getInitializers().isEmpty()) {
                List<String> rows=n.getInitializers().stream().map(this::raw).toList();
                if (rows.stream().anyMatch(s->s.startsWith("{\"ch1\"") || s.equals("\"ch1\""))
                        && rows.stream().anyMatch(s->s.startsWith("{\"ch2\"") || s.equals("\"ch2\""))) {
                    String keep=rows.stream().filter(s->!otherChapter(s)).collect(Collectors.joining(","));
                    replace(start(n.getInitializers().getFirst()),end(n.getInitializers().getLast()),keep);
                    return null;
                }
            }
            return super.visitNewArray(n,v);
        }
    }
}

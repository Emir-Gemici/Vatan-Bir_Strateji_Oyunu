using System;
using System.Diagnostics;
using System.Globalization;
using System.IO;
using System.IO.Compression;
using System.Linq;
using System.Reflection;
using System.Security.Cryptography;
using System.Text;
using System.Text.RegularExpressions;
using System.Threading;
using System.Windows.Forms;

#if !CUSTOM_ASSEMBLY_INFO
[assembly: AssemblyTitle("VATAN 3D — v7.0.0-M4")]
[assembly: AssemblyProduct("VATAN")]
[assembly: AssemblyVersion("7.0.0.0")]
[assembly: AssemblyFileVersion("7.0.0.0")]
[assembly: AssemblyInformationalVersion("7.0.0-M4")]
#endif

class WindowsLauncher {
    [STAThread]
    static int Main(string[] args) {
        bool verify = args.Length == 2 && args[0] == "--extract";
        bool en = IsEnglish(args);
        string staging = null;
        try {
            var assembly = Assembly.GetExecutingAssembly();
            string infoVer = GetInformationalVersion(assembly);
            string zipSha12 = ComputeEmbeddedZipSha12(assembly);
            string safeVer = SanitizeFolderToken(infoVer);
            string folderKey = "v" + safeVer + "-" + zipSha12;
            string rawRoot = verify
                ? Path.GetFullPath(args[1])
                : Path.Combine(Isolated() ? Path.Combine(ProfileDirectory(en), "runtime")
                    : Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "VATAN"), folderKey);
            string root = rawRoot.TrimEnd(Path.DirectorySeparatorChar, Path.AltDirectorySeparatorChar);
            string gameDiscrete = Path.Combine(root, "VATAN.exe");
            string gamePowerSave = Path.Combine(root, "VATAN-PowerSave.exe");

            // Never remove an existing active directory, even after a failed first launch.
            if (verify && Directory.Exists(root)) throw new IOException(L(en, "Hedef klasör zaten var: ", "Target folder already exists: ") + root);
            for (int i = 1; !verify && Directory.Exists(root) && !HasRuntime(root); i++) {
                if (i > 32) throw new IOException(L(en, "Eksik kurulumlar bulundu: ", "Incomplete installations found: ") + rawRoot);
                root = rawRoot + ".r" + i;
                gameDiscrete = Path.Combine(root, "VATAN.exe");
                gamePowerSave = Path.Combine(root, "VATAN-PowerSave.exe");
            }
            if (verify || !HasRuntime(root)) {
                staging = root + "." + Guid.NewGuid().ToString("N");
                Directory.CreateDirectory(staging);

                using (var stream = assembly.GetManifestResourceStream("game.zip")) {
                    if (stream == null) throw new InvalidDataException(L(en, "Gömülü game.zip kaynağı bulunamadı.", "Embedded game.zip resource was not found."));
                    using (var progress = new Form {
                        Text = L(en,
                            "VATAN v" + infoVer + "  •  Oyun dosyaları hazırlanıyor",
                            "VATAN v" + infoVer + "  •  Preparing game files"),
                        StartPosition = FormStartPosition.CenterScreen,
                        Width = 440, Height = 90,
                        ControlBox = false, FormBorderStyle = FormBorderStyle.FixedDialog
                    })
                    using (var archive = new ZipArchive(stream, ZipArchiveMode.Read)) {
                        var bar = new ProgressBar { Dock = DockStyle.Fill, Maximum = Math.Max(1, archive.Entries.Count) };
                        progress.Controls.Add(bar);
                        if (!verify) progress.Show();
                        string stagingPrefix = Path.GetFullPath(staging) + Path.DirectorySeparatorChar;
                        const int maxEntries = 2000;
                        const long maxTotalBytes = 1024L * 1024L * 1024L;
                        if (archive.Entries.Count > maxEntries)
                            throw new InvalidDataException(L(en, "Arşiv giriş sınırı aşıldı.", "Archive entry limit exceeded."));
                        long totalExtracted = 0;
                        byte[] copyBuf = new byte[65536];
                        foreach (var entry in archive.Entries) {
                            string file = Path.GetFullPath(Path.Combine(staging, entry.FullName));
                            if (!file.StartsWith(stagingPrefix, StringComparison.OrdinalIgnoreCase))
                                throw new InvalidDataException(L(en, "Geçersiz arşiv yolu: ", "Invalid archive path: ") + entry.FullName);
                            Directory.CreateDirectory(Path.GetDirectoryName(file));
                            if (entry.Name.Length > 0) {
                                using (var src = entry.Open())
                                using (var dst = new FileStream(file, FileMode.CreateNew, FileAccess.Write, FileShare.None)) {
                                    int nRead;
                                    while ((nRead = src.Read(copyBuf, 0, copyBuf.Length)) > 0) {
                                        totalExtracted += nRead;
                                        if (totalExtracted > maxTotalBytes)
                                            throw new InvalidDataException(L(en, "Arşiv boyut sınırı aşıldı.", "Archive size limit exceeded."));
                                        dst.Write(copyBuf, 0, nRead);
                                    }
                                }
                            }
                            if (bar.Value < bar.Maximum) bar.Value++;
                            Application.DoEvents();
                        }
                    }
                }

                if (!HasRuntime(staging)) throw new InvalidDataException(L(en, "Paket çalışma zamanı eksik.", "Package runtime is incomplete."));
                bool moved = false;
                Exception lastErr = null;
                for (int attempt = 0; attempt < 5; attempt++) {
                    try {
                        Directory.Move(staging, root);
                        staging = null;
                        moved = true;
                        break;
                    } catch (Exception ex) {
                        if (!(ex is IOException || ex is UnauthorizedAccessException)) throw;
                        if (!verify && HasRuntime(root)) {
                            moved = true;
                            break;
                        }
                        lastErr = ex;
                        Thread.Sleep(250 * (attempt + 1));
                    }
                }
                if (!moved && lastErr != null) throw lastErr;
            }

            if (!verify && !Isolated() && HasRuntime(root)) {
                PruneStaleRuntimeFolders(root);
            }

            if (!File.Exists(gameDiscrete)) throw new FileNotFoundException(gameDiscrete);
            if (!verify) {
                bool usePowerSave = ShouldUsePowerSaveHost(args, en);
                string targetExe = (usePowerSave && File.Exists(gamePowerSave)) ? gamePowerSave : gameDiscrete;
                var psi = new ProcessStartInfo(targetExe) {
                    WorkingDirectory = root,
                    Arguments = string.Join(" ", args.Select(QuoteArg))
                };
                try {
                    using (Process.Start(psi)) { }
                } catch (System.ComponentModel.Win32Exception error) {
                    string detail = Path.GetFileName(targetExe) + " (Windows " + error.NativeErrorCode + ")\n"
                        + error.Message + "\n\n"
                        + L(en,
                            "Uygulama Denetimi engeli varsa cihaz yöneticisine bu dosya adını ve hata kodunu iletin. Windows günlükleri: Microsoft-Windows-CodeIntegrity/Operational (3077).",
                            "If blocked by Windows App Control, provide this file name and error code to the device administrator. Windows logs: Microsoft-Windows-CodeIntegrity/Operational (3077).");
                    throw new InvalidOperationException(detail, error);
                }
            }
            return 0;
        } catch (Exception e) {
            if (!verify && !Isolated()) MessageBox.Show(e.Message, L(en, "VATAN başlatılamadı", "VATAN could not start"));
            else Console.Error.WriteLine(e.Message);
            return 1;
        } finally {
            if (!string.IsNullOrEmpty(staging) && Directory.Exists(staging)) {
                try { Directory.Delete(staging, true); } catch { }
            }
        }
    }

    static string L(bool en, string tr, string enText) {
        return en ? enText : tr;
    }

    static bool IsEnglish(string[] args) {
        if (args != null) {
            foreach (var raw in args) {
                if (raw == null) continue;
                if (raw.StartsWith("--lang=", StringComparison.OrdinalIgnoreCase) || raw.StartsWith("-lang=", StringComparison.OrdinalIgnoreCase)) {
                    string val = raw.Substring(raw.IndexOf('=') + 1).Trim();
                    if (string.Equals(val, "en", StringComparison.OrdinalIgnoreCase)) return true;
                    if (string.Equals(val, "tr", StringComparison.OrdinalIgnoreCase)) return false;
                }
            }
        }
        try {
            string profilePath = Path.Combine(ProfileDirectory(false), "profile.json");
            if (File.Exists(profilePath)) {
                string json = File.ReadAllText(profilePath, Encoding.UTF8);
                var mLang = Regex.Match(json, "\"language\"\\s*:\\s*\"([^\"]+)\"");
                if (mLang.Success) {
                    string val = mLang.Groups[1].Value.Trim();
                    if (string.Equals(val, "en", StringComparison.OrdinalIgnoreCase)) return true;
                    if (string.Equals(val, "tr", StringComparison.OrdinalIgnoreCase)) return false;
                }
            }
        } catch {
            // Fall back safely to Windows UI culture
        }
        return !string.Equals(CultureInfo.CurrentUICulture.TwoLetterISOLanguageName, "tr", StringComparison.OrdinalIgnoreCase);
    }

    static void PruneStaleRuntimeFolders(string activeRoot) {
        try {
            string fullActive = Path.GetFullPath(activeRoot).TrimEnd(Path.DirectorySeparatorChar, Path.AltDirectorySeparatorChar);
            string parent = Path.GetDirectoryName(fullActive);
            if (string.IsNullOrEmpty(parent) || !Directory.Exists(parent)) return;
            DateTime cutoff = DateTime.UtcNow.AddMinutes(-10);
            var versionedPattern = new Regex(@"^v[0-9].*-[0-9a-f]{12}(\.r\d+)?$", RegexOptions.IgnoreCase);
            var legacyGuidPattern = new Regex(@"^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$", RegexOptions.IgnoreCase);
            foreach (var dir in Directory.GetDirectories(parent)) {
                try {
                    string fullDir = Path.GetFullPath(dir).TrimEnd(Path.DirectorySeparatorChar, Path.AltDirectorySeparatorChar);
                    if (string.Equals(fullDir, fullActive, StringComparison.OrdinalIgnoreCase)) continue;
                    string name = Path.GetFileName(fullDir);
                    if (!versionedPattern.IsMatch(name) && !legacyGuidPattern.IsMatch(name)) continue;
                    if (Directory.GetLastWriteTimeUtc(fullDir) >= cutoff) continue;
                    Directory.Delete(fullDir, true);
                } catch {
                    // Skip locked or currently running runtime folders safely.
                }
            }
        } catch {
            // Pruning is best-effort and must never block launching the game.
        }
    }

    static bool HasRuntime(string root) {
        return File.Exists(Path.Combine(root, "VATAN.exe")) &&
               File.Exists(Path.Combine(root, "app", "vatan.jar")) &&
               File.Exists(Path.Combine(root, "app", "VATAN.cfg")) &&
               File.Exists(Path.Combine(root, "runtime", "bin", "server", "jvm.dll"));
    }

    static bool Isolated() {
        return String.Equals(Environment.GetEnvironmentVariable("VATAN_REQUIRE_ISOLATED_PROFILE"),
                             "true", StringComparison.OrdinalIgnoreCase);
    }

    static string ProfileDirectory(bool en) {
        string home = Environment.GetFolderPath(Environment.SpecialFolder.UserProfile);
        string custom = Environment.GetEnvironmentVariable("VATAN_PROFILE_DIR");
        if (!String.IsNullOrWhiteSpace(custom)) {
            if (!Path.IsPathRooted(custom)) throw new IOException(L(en, "Mutlak profil yolu gerekli.", "An absolute profile path is required."));
            string dir = Path.GetFullPath(custom).TrimEnd(Path.DirectorySeparatorChar);
            if (Isolated()) {
                foreach (string name in new [] { ".vatan", ".vatan-demo" }) {
                    string user = Path.Combine(home, name) + Path.DirectorySeparatorChar;
                    if ((dir + Path.DirectorySeparatorChar).StartsWith(user, StringComparison.OrdinalIgnoreCase))
                        throw new IOException(L(en, "Yalıtılmış profil gerçek kayıt dizinini kullanamaz.", "Isolated profile cannot use the real save directory."));
                }
                for (var node = new DirectoryInfo(dir); node != null; node = node.Parent)
                    if (node.Exists && (node.Attributes & FileAttributes.ReparsePoint) != 0)
                        throw new IOException(L(en, "Yalıtılmış profil bağlantı içeremez.", "Isolated profile cannot contain reparse points."));
            }
            return dir;
        }
        if (Isolated()) throw new IOException(L(en, "VATAN_PROFILE_DIR gerekli.", "VATAN_PROFILE_DIR is required."));
#if DEMO
        return Path.Combine(home, ".vatan-demo");
#else
        return Path.Combine(home, ".vatan");
#endif
    }

    static string GetInformationalVersion(Assembly assembly) {
        var attr = (AssemblyInformationalVersionAttribute)Attribute.GetCustomAttribute(
            assembly, typeof(AssemblyInformationalVersionAttribute));
        if (attr != null && !string.IsNullOrWhiteSpace(attr.InformationalVersion)) {
            return attr.InformationalVersion.Trim();
        }
        return "7.0.0-local";
    }

    static string ComputeEmbeddedZipSha12(Assembly assembly) {
        using (var stream = assembly.GetManifestResourceStream("game.zip")) {
            if (stream == null) return "nozip0000000";
            using (var sha = SHA256.Create()) {
                byte[] hash = sha.ComputeHash(stream);
                var sb = new StringBuilder(12);
                for (int i = 0; i < 6; i++) {
                    sb.Append(hash[i].ToString("x2"));
                }
                return sb.ToString();
            }
        }
    }

    static string SanitizeFolderToken(string value) {
        if (string.IsNullOrWhiteSpace(value)) return "7.0.0";
        string cleaned = Regex.Replace(value.Trim(), @"[^A-Za-z0-9._-]", "-");
        cleaned = cleaned.Trim('-', '.');
        if (cleaned.Length > 48) cleaned = cleaned.Substring(0, 48).Trim('-', '.');
        return string.IsNullOrEmpty(cleaned) ? "7.0.0" : cleaned;
    }

    static bool ShouldUsePowerSaveHost(string[] args, bool en) {
        foreach (var raw in args) {
            if (raw != null && raw.StartsWith("--gpu-mode=", StringComparison.OrdinalIgnoreCase)) {
                string mode = raw.Substring("--gpu-mode=".Length).Trim().ToUpperInvariant();
                if (mode == "POWER_SAVING" || mode == "INTEGRATED" || mode == "IGPU" || mode == "LOW_POWER") {
                    return true;
                }
                if (mode == "AUTO_DGPU" || mode == "HIGH_PERFORMANCE" || mode == "DGPU") {
                    return false;
                }
            }
        }
        try {
            string profilePath = Path.Combine(ProfileDirectory(en), "profile.json");
            if (File.Exists(profilePath)) {
                string json = File.ReadAllText(profilePath, Encoding.UTF8);
                var mPref = Regex.Match(json, "\"gpuPreference\"\\s*:\\s*\"([^\"]+)\"");
                if (mPref.Success) {
                    string pref = mPref.Groups[1].Value.Trim().ToUpperInvariant();
                    if (pref == "POWER_SAVING") return true;
                    if (pref == "MANUAL") {
                        var mKind = Regex.Match(json, "\"manualGpuKind\"\\s*:\\s*\"([^\"]+)\"");
                        if (mKind.Success && mKind.Groups[1].Value.Trim().ToUpperInvariant() == "INTEGRATED") {
                            return true;
                        }
                    }
                }
            }
        } catch {
            // Fall back safely to discrete-GPU-preferred native host
        }
        return false;
    }

    static string QuoteArg(string arg) {
        if (string.IsNullOrEmpty(arg)) return "\"\"";
        if (arg.IndexOfAny(new[] { ' ', '\t', '"' }) < 0) return arg;
        var sb = new StringBuilder();
        sb.Append('"');
        int bs = 0;
        foreach (char c in arg) {
            if (c == '\\') {
                bs++;
            } else if (c == '"') {
                sb.Append('\\', bs * 2 + 1).Append('"');
                bs = 0;
            } else {
                if (bs > 0) { sb.Append('\\', bs); bs = 0; }
                sb.Append(c);
            }
        }
        if (bs > 0) sb.Append('\\', bs * 2);
        sb.Append('"');
        return sb.ToString();
    }
}

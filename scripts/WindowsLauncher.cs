using System;
using System.Diagnostics;
using System.IO;
using System.IO.Compression;
using System.Linq;
using System.Reflection;
using System.Threading;
using System.Windows.Forms;

[assembly: AssemblyTitle("VATAN 3D")]
[assembly: AssemblyProduct("VATAN")]
[assembly: AssemblyVersion("5.2.0.0")]
[assembly: AssemblyFileVersion("5.2.0.0")]

class WindowsLauncher {
    [STAThread]
    static int Main(string[] args) {
        bool verify = args.Length == 2 && args[0] == "--extract";
        string staging = null;
        try {
            var assembly = Assembly.GetExecutingAssembly();
            string rawRoot = verify
                ? Path.GetFullPath(args[1])
                : Path.Combine(
                    Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
                    "VATAN",
                    assembly.ManifestModule.ModuleVersionId.ToString("N"));
            string root = rawRoot.TrimEnd(Path.DirectorySeparatorChar, Path.AltDirectorySeparatorChar);
            string game = Path.Combine(root, "VATAN.exe");

            if (verify || !File.Exists(game)) {
                if (Directory.Exists(root)) throw new IOException("Hedef klasör zaten var: " + root);
                staging = root + "." + Guid.NewGuid().ToString("N");
                Directory.CreateDirectory(staging);

                using (var stream = assembly.GetManifestResourceStream("game.zip")) {
                    if (stream == null) throw new InvalidDataException("Gömülü game.zip kaynağı bulunamadı.");
                    using (var progress = new Form {
                        Text = "VATAN  •  Oyun dosyaları hazırlanıyor",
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
                            throw new InvalidDataException("Arşiv giriş sınırı aşıldı.");
                        long totalExtracted = 0;
                        foreach (var entry in archive.Entries) {
                            totalExtracted += entry.Length;
                            if (totalExtracted > maxTotalBytes)
                                throw new InvalidDataException("Arşiv boyut sınırı aşıldı.");
                            string file = Path.GetFullPath(Path.Combine(staging, entry.FullName));
                            if (!file.StartsWith(stagingPrefix, StringComparison.OrdinalIgnoreCase))
                                throw new InvalidDataException("Geçersiz arşiv yolu: " + entry.FullName);
                            Directory.CreateDirectory(Path.GetDirectoryName(file));
                            if (entry.Name.Length > 0) entry.ExtractToFile(file, true);
                            if (bar.Value < bar.Maximum) bar.Value++;
                            Application.DoEvents();
                        }
                    }
                }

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
                        if (File.Exists(game)) {
                            moved = true;
                            break;
                        }
                        lastErr = ex;
                        Thread.Sleep(250 * (attempt + 1));
                    }
                }
                if (!moved && lastErr != null) throw lastErr;
            }

            if (!File.Exists(game)) throw new FileNotFoundException(game);
            if (!verify) {
                var psi = new ProcessStartInfo(game) {
                    WorkingDirectory = root,
                    Arguments = string.Join(" ", args.Select(QuoteArg))
                };
                using (Process.Start(psi)) { }
            }
            return 0;
        } catch (Exception e) {
            if (!verify) MessageBox.Show(e.Message, "VATAN başlatılamadı");
            return 1;
        } finally {
            if (!string.IsNullOrEmpty(staging) && Directory.Exists(staging)) {
                try { Directory.Delete(staging, true); } catch { }
            }
        }
    }

    static string QuoteArg(string arg) {
        if (string.IsNullOrEmpty(arg)) return "\"\"";
        if (arg.IndexOfAny(new[] { ' ', '\t', '"' }) < 0) return arg;
        var sb = new System.Text.StringBuilder();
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

using System;
using System.Diagnostics;
using System.IO;
using System.IO.Compression;
using System.Reflection;
using System.Windows.Forms;

[assembly: AssemblyTitle("VATAN 3D")]
[assembly: AssemblyProduct("VATAN")]
[assembly: AssemblyVersion("4.7.0.0")]

class WindowsLauncher {
    [STAThread]
    static int Main(string[] args) {
        bool verify = args.Length == 2 && args[0] == "--extract";
        try {
            var assembly = Assembly.GetExecutingAssembly();
            string root = verify ? Path.GetFullPath(args[1]) : Path.Combine(
                Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
                "VATAN", assembly.ManifestModule.ModuleVersionId.ToString("N"));
            string game = Path.Combine(root, "VATAN.exe");
            if (verify || !File.Exists(game)) {
                if (Directory.Exists(root)) throw new IOException("Hedef klasör zaten var: " + root);
                string staging = root + "." + Guid.NewGuid().ToString("N");
                Directory.CreateDirectory(staging);
                using (var progress = new Form { Text = "VATAN  •  Oyun dosyaları hazırlanıyor",
                    StartPosition = FormStartPosition.CenterScreen, Width = 440, Height = 90,
                    ControlBox = false, FormBorderStyle = FormBorderStyle.FixedDialog })
                using (var stream = assembly.GetManifestResourceStream("game.zip"))
                using (var archive = new ZipArchive(stream, ZipArchiveMode.Read)) {
                    var bar = new ProgressBar { Dock = DockStyle.Fill, Maximum = archive.Entries.Count };
                    progress.Controls.Add(bar);
                    if (!verify) progress.Show();
                    foreach (var entry in archive.Entries) {
                        string file = Path.GetFullPath(Path.Combine(staging, entry.FullName));
                        if (!file.StartsWith(staging + Path.DirectorySeparatorChar, StringComparison.OrdinalIgnoreCase))
                            throw new InvalidDataException(entry.FullName);
                        Directory.CreateDirectory(Path.GetDirectoryName(file));
                        if (entry.Name.Length > 0) entry.ExtractToFile(file);
                        bar.Value++;
                        Application.DoEvents();
                    }
                }
                Directory.Move(staging, root);
            }
            if (!File.Exists(game)) throw new FileNotFoundException(game);
            if (!verify) Process.Start(new ProcessStartInfo(game) { WorkingDirectory = root });
            return 0;
        } catch (Exception e) {
            if (!verify) MessageBox.Show(e.Message, "VATAN başlatılamadı");
            return 1;
        }
    }
}

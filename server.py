#!/usr/bin/env python3
import http.server
import socketserver
import os
import urllib.parse
import mimetypes

PORT = 3000
BASE_DIR = "/app/applet"

# Ensure MIME types
mimetypes.add_type("application/vnd.android.package-archive", ".apk")
mimetypes.add_type("application/zip", ".zip")
mimetypes.add_type("application/pdf", ".pdf")
mimetypes.add_type("text/csv", ".csv")
mimetypes.add_type("image/png", ".png")
mimetypes.add_type("image/jpeg", ".jpg")

HTML_PAGE = """<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>SmartStock v1.3 - Téléchargement du Package Officiel</title>
  <style>
    :root {
      --primary: #1976D2;
      --primary-dark: #0D47A1;
      --secondary: #00796B;
      --accent: #E65100;
      --bg: #F4F6F9;
      --card-bg: #FFFFFF;
      --text: #212121;
      --text-muted: #555555;
      --border: #E0E0E0;
      --success: #2E7D32;
    }
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body {
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
      background-color: var(--bg);
      color: var(--text);
      line-height: 1.6;
      padding: 16px;
    }
    .container {
      max-width: 860px;
      margin: 0 auto;
    }
    header {
      background: linear-gradient(135deg, #1565C0, #0D47A1);
      color: white;
      padding: 28px 20px;
      border-radius: 16px;
      text-align: center;
      margin-bottom: 20px;
      box-shadow: 0 4px 14px rgba(21, 101, 192, 0.25);
    }
    .header-logo-row {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 16px;
      margin-bottom: 12px;
    }
    .app-logo-img {
      width: 75px;
      height: 75px;
      border-radius: 16px;
      background: white;
      padding: 6px;
      box-shadow: 0 4px 10px rgba(0,0,0,0.2);
      object-fit: contain;
    }
    header h1 {
      font-size: 2rem;
      font-weight: 800;
      letter-spacing: -0.5px;
    }
    .badge {
      display: inline-block;
      background-color: #2E7D32;
      color: white;
      font-size: 0.85rem;
      font-weight: 700;
      padding: 4px 14px;
      border-radius: 20px;
      margin-top: 6px;
    }
    header p {
      font-size: 1.05rem;
      opacity: 0.95;
      margin-top: 10px;
    }
    .author-badge {
      margin-top: 10px;
      font-size: 0.9rem;
      background: rgba(255,255,255,0.18);
      padding: 6px 18px;
      border-radius: 30px;
      display: inline-block;
    }
    .alert-box {
      background-color: #E8F5E9;
      border: 1.5px solid #81C784;
      color: #1B5E20;
      padding: 16px 20px;
      border-radius: 12px;
      margin-bottom: 22px;
      display: flex;
      align-items: center;
      gap: 14px;
      box-shadow: 0 2px 6px rgba(46,125,50,0.1);
    }
    .grid {
      display: grid;
      grid-template-columns: 1fr;
      gap: 18px;
      margin-bottom: 22px;
    }
    @media (min-width: 650px) {
      .grid-2 {
        grid-template-columns: 1fr 1fr;
      }
    }
    .card {
      background: var(--card-bg);
      border-radius: 14px;
      padding: 24px;
      border: 1px solid var(--border);
      box-shadow: 0 2px 8px rgba(0,0,0,0.05);
      display: flex;
      flex-direction: column;
      justify-content: space-between;
      transition: transform 0.15s ease, box-shadow 0.15s ease;
    }
    .card:hover {
      box-shadow: 0 6px 18px rgba(0,0,0,0.09);
    }
    .card-featured {
      border: 2px solid #1976D2;
      background: #F8FBFE;
    }
    .card-title {
      font-size: 1.3rem;
      font-weight: 700;
      color: var(--primary-dark);
      margin-bottom: 10px;
      display: flex;
      align-items: center;
      gap: 10px;
    }
    .card-desc {
      color: var(--text-muted);
      font-size: 0.93rem;
      margin-bottom: 16px;
    }
    .meta-list {
      list-style: none;
      font-size: 0.88rem;
      color: #444;
      margin-bottom: 18px;
    }
    .meta-list li {
      padding: 5px 0;
      border-bottom: 1px dashed #E5E5E5;
      display: flex;
      justify-content: space-between;
    }
    .meta-list li strong {
      color: #222;
    }
    .btn {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      gap: 10px;
      padding: 15px 22px;
      border-radius: 12px;
      font-size: 1.05rem;
      font-weight: 700;
      text-decoration: none;
      cursor: pointer;
      border: none;
      transition: all 0.2s ease;
      text-align: center;
    }
    .btn-primary {
      background: #1976D2;
      color: white !important;
      box-shadow: 0 4px 12px rgba(25, 118, 210, 0.35);
    }
    .btn-primary:hover {
      background: #1565C0;
      box-shadow: 0 6px 16px rgba(25, 118, 210, 0.45);
      transform: translateY(-1px);
    }
    .btn-secondary {
      background: #00796B;
      color: white !important;
    }
    .btn-secondary:hover {
      background: #00695C;
    }
    .btn-outline {
      background: white;
      border: 2px solid #1976D2;
      color: #1976D2 !important;
    }
    .btn-outline:hover {
      background: #E3F2FD;
    }
    .feature-tag {
      display: inline-block;
      background: #E3F2FD;
      color: #0D47A1;
      font-size: 0.78rem;
      font-weight: 600;
      padding: 3px 8px;
      border-radius: 6px;
      margin-right: 4px;
      margin-bottom: 6px;
    }
    .instructions-card {
      background: white;
      border-radius: 14px;
      padding: 22px;
      border: 1px solid var(--border);
      margin-bottom: 22px;
    }
    .instructions-card h3 {
      font-size: 1.15rem;
      margin-bottom: 14px;
      display: flex;
      align-items: center;
      gap: 8px;
    }
    .steps {
      padding-left: 20px;
    }
    .steps li {
      margin-bottom: 10px;
      font-size: 0.95rem;
    }
    #download-status {
      display: none;
      padding: 12px;
      margin-top: 12px;
      background: #E8F5E9;
      border: 1px solid #81C784;
      border-radius: 8px;
      color: #2E7D32;
      font-weight: 600;
      font-size: 0.9rem;
      text-align: center;
    }
    .author-card {
      background: white;
      border-radius: 14px;
      padding: 20px;
      border: 1px solid var(--border);
      margin-bottom: 22px;
      display: flex;
      flex-direction: row;
      gap: 20px;
      align-items: center;
    }
    .author-card img {
      width: 100px;
      height: 125px;
      object-fit: cover;
      border-radius: 12px;
      border: 2px solid #1976D2;
    }
    footer {
      text-align: center;
      padding: 24px;
      color: var(--text-muted);
      font-size: 0.85rem;
      border-top: 1px solid var(--border);
      margin-top: 20px;
    }
  </style>
</head>
<body>
  <div class="container">
    <header>
      <div class="header-logo-row">
        <img src="/logo.png" alt="SmartStock Logo" class="app-logo-img" />
        <div>
          <h1>SmartStock v1.3</h1>
          <span class="badge">Version Finale Officielle Certifiée</span>
        </div>
      </div>
      <p>Système Professionnel de Gestion de Ventes, Caisse, Stock, Dettes & Facturation</p>
      <div class="author-badge">Concepteur & Développeur : Arsène KAPEND A KALEND</div>
    </header>

    <div class="alert-box">
      <span style="font-size: 1.8rem;">📦</span>
      <div>
        <strong>Package APK Certifié & Intègre :</strong> L'APK a été nettoyé et recompilé en mode Release optimisé, avec compatibilité universelle (minSdk 24 - Android 7.0 à Android 15+), alignement 4-octets et signature v2/v3 certifiée. L'erreur « package corrompu » est entièrement corrigée !
      </div>
    </div>

    <!-- Designer Spotlight Card -->
    <div class="author-card">
      <div style="width: 60px; height: 60px; border-radius: 50%; background: #1976D2; color: white; display: flex; align-items: center; justify-content: center; font-size: 1.6rem; font-weight: bold; flex-shrink: 0;">
        AK
      </div>
      <div>
        <h3 style="color: #0D47A1; margin-bottom: 4px;">Arsène KAPEND A KALEND</h3>
        <p style="color: #00796B; font-weight: 600; font-size: 0.95rem; margin-bottom: 6px;">Ingénieur Logiciel & Architecte Réseaux et Télécoms</p>
        <p style="color: #555; font-size: 0.88rem; line-height: 1.4;">
          Diplômé en Réseaux et Télécoms (Université Technologique M'siri 1er de Bunkeya, 2022). Concepteur exclusif de SmartStock.
        </p>
      </div>
    </div>

    <div class="grid">
      <!-- APK Card -->
      <div class="card card-featured">
        <div>
          <div class="card-title">
            <span>📲</span> Application Android APK (SmartStock.apk)
          </div>
          <div class="card-desc">
            Le fichier d'installation final (.apk) prêt pour tout smartphone ou tablette Android. Tous les correctifs et fonctionnalités sont actifs :
          </div>
          
          <div style="margin-bottom: 14px;">
            <span class="feature-tag">✅ Mouvement de Stock &amp; Entrée Marché</span>
            <span class="feature-tag">✅ Vente par Jour &amp; Clôture Semaine PDF</span>
            <span class="feature-tag">✅ Vente Comptant &amp; Vente Crédit</span>
            <span class="feature-tag">✅ Boutons Retour sur chaque fenêtre &amp; dialogue</span>
            <span class="feature-tag">✅ Export PDF WhatsApp &amp; Impression</span>
            <span class="feature-tag">✅ Prêt pour compilation GitHub Actions</span>
            <span class="feature-tag">✅ Tickets de caisse &amp; Bilans PDF</span>
          </div>

          <ul class="meta-list">
            <li><span>Nom du package :</span> <strong>SmartStock.apk</strong></li>
            <li><span>Taille exacte :</span> <strong>13.1 Mo (13 780 971 octets)</strong></li>
            <li><span>Version :</span> <strong>1.3 (Build 4 - Release certifiée)</strong></li>
            <li><span>Compatibilité système :</span> <strong>Android 7.0 à Android 15+ (Universel)</strong></li>
            <li><span>Signature :</span> <strong>APK Signature Scheme v2 &amp; v3 (Intégrité vérifiée)</strong></li>
          </ul>
        </div>

        <div style="display: flex; flex-direction: column; gap: 10px; margin-top: 14px;">
          <a href="/SmartStock.apk" class="btn btn-primary" download="SmartStock.apk" target="_blank" rel="noopener noreferrer" onclick="handleDirectDownload(event, '/SmartStock.apk')">
            ⬇️ Télécharger SmartStock.apk (13.1 Mo)
          </a>
          <button class="btn btn-outline" style="border: 2px dashed #1976D2;" onclick="copyDirectLink()">
            📋 Copier le lien direct de l'APK (Pour Chrome mobile)
          </button>
          <button id="btn-save-gdrive" class="btn" style="background: #0F9D58; color: white;" onclick="saveToGoogleDrive()">
            <svg style="width: 20px; height: 20px;" viewBox="0 0 24 24"><path fill="currentColor" d="M7.71 3.5L1.15 15l3.43 6l6.55-11.5M9.73 15L6.3 21h13.12l3.43-6M22.28 14.07L15.42 2.12H8.57l6.85 11.95"/></svg>
            <span>☁️ Enregistrer le package final dans mon Google Drive</span>
          </button>
          <a href="/SmartStock_v1.3.apk" class="btn btn-outline" download="SmartStock_v1.3.apk" target="_blank" rel="noopener noreferrer">
            🔄 Lien Miroir Alternatif : SmartStock_v1.3.apk
          </a>
          <div id="gdrive-status" style="display: none; padding: 12px; border-radius: 8px; font-size: 0.92rem; text-align: center;"></div>
          <div id="download-status">
            ⏳ Téléchargement démarré en streaming direct ! Regardez dans vos notifications ou votre dossier Téléchargements.
          </div>
        </div>
      </div>
    </div>

    <div class="grid grid-2">
      <!-- ZIP Card -->
      <div class="card">
        <div>
          <div class="card-title">
            <span>📦</span> Package Complet Tout-en-Un (ZIP)
          </div>
          <div class="card-desc">
            Archive universelle contenant l'intégralité du projet : code source Android Studio + GitHub Actions CI/CD + l'APK final d'installation + Documentation PDF + Registre des 5000 codes.
          </div>
          <ul class="meta-list">
            <li><span>Fichier :</span> <strong>SmartStock_Projet_Complet.zip</strong></li>
            <li><span>Taille :</span> <strong>13.4 Mo</strong></li>
            <li><span>Contenu :</span> <strong>Code Source + GitHub CI + APK + Docs</strong></li>
          </ul>
        </div>
        <a href="/SmartStock_Projet_Complet.zip" class="btn btn-secondary" download="SmartStock_Projet_Complet.zip" target="_blank" rel="noopener noreferrer" onclick="handleDirectDownload(event, '/SmartStock_Projet_Complet.zip')">
          ⬇️ Télécharger le Package Complet (.zip - 13.4 Mo)
        </a>
      </div>

      <!-- Docs Card -->
      <div class="card">
        <div>
          <div class="card-title">
            <span>📑</span> Documentation Complète (PDF)
          </div>
          <div class="card-desc">
            Manuel d'utilisation officiel illustré pour les vendeurs, gestionnaires et administrateurs.
          </div>
          <ul class="meta-list">
            <li><span>Fichier :</span> <strong>DOCUMENTATION_APPLICATION_SMARTSTOCK.pdf</strong></li>
            <li><span>Taille :</span> <strong>942 Ko</strong></li>
            <li><span>Pages :</span> <strong>Guide complet avec captures</strong></li>
          </ul>
        </div>
        <a href="/DOCUMENTATION_APPLICATION_SMARTSTOCK.pdf" class="btn btn-outline" download="DOCUMENTATION_APPLICATION_SMARTSTOCK.pdf">
          ⬇️ Télécharger la Documentation (PDF)
        </a>
      </div>
    </div>

    <div class="grid grid-2">
      <!-- Registre PDF Card -->
      <div class="card">
        <div>
          <div class="card-title">
            <span>🔑</span> Registre 5000 Codes Concepteur (PDF)
          </div>
          <div class="card-desc">
            Registre officiel certifié contenant l'ensemble des 5000 codes de déverrouillage de licence.
          </div>
          <ul class="meta-list">
            <li><span>Fichier :</span> <strong>REGISTRE_OFFICIEL_5000_CODES_CONCEPTEUR.pdf</strong></li>
            <li><span>Taille :</span> <strong>1.6 Mo</strong></li>
          </ul>
        </div>
        <a href="/REGISTRE_OFFICIEL_5000_CODES_CONCEPTEUR.pdf" class="btn btn-outline" download="REGISTRE_OFFICIEL_5000_CODES_CONCEPTEUR.pdf">
          ⬇️ Télécharger le Registre PDF
        </a>
      </div>

      <!-- Registre CSV Card -->
      <div class="card">
        <div>
          <div class="card-title">
            <span>📊</span> Registre des Codes (CSV / Excel)
          </div>
          <div class="card-desc">
            Tableau des 5000 codes concepteurs pour traitement informatique ou import tableur.
          </div>
          <ul class="meta-list">
            <li><span>Fichier :</span> <strong>REGISTRE_5000_CODES_CONCEPTEUR.csv</strong></li>
            <li><span>Taille :</span> <strong>499 Ko</strong></li>
          </ul>
        </div>
        <a href="/REGISTRE_5000_CODES_CONCEPTEUR.csv" class="btn btn-outline" download="REGISTRE_5000_CODES_CONCEPTEUR.csv">
          ⬇️ Télécharger les Codes (CSV)
        </a>
      </div>
    </div>

    <!-- Instructions -->
    <div class="instructions-card">
      <h3>📲 Guide d'installation étape par étape sur smartphone Android :</h3>
      <ol class="steps">
        <li>Touchez le bouton bleu <strong>« Télécharger SmartStock.apk »</strong> ci-dessus.</li>
        <li>Une fois le téléchargement terminé (vérifiez dans la barre de notifications en haut de votre écran), appuyez sur le fichier <strong>SmartStock.apk</strong>.</li>
        <li>Si votre téléphone affiche un avertissement de sécurité standard concernant les applications extérieures au Play Store :
          <br>&rarr; Appuyez sur <strong>« Paramètres »</strong> puis activez <strong>« Autoriser depuis cette source »</strong>.
        </li>
        <li>Touchez <strong>« Installer »</strong> puis <strong>« Ouvrir »</strong>.</li>
        <li>SmartStock se lance directement avec toutes vos mises à jour !</li>
      </ol>
    </div>

    <footer>
      <p>SmartStock &copy; 2026 - Conçu & Développé par <strong>Arsène KAPEND A KALEND</strong>.</p>
      <p>Tous droits réservés. Version 1.3 Production Release.</p>
    </footer>
  </div>

  <script src="https://accounts.google.com/gsi/client" async defer></script>
  <script>
    const CLIENT_ID = "961769709386-83hi427hlii45idpad206d86ahh8evr4.apps.googleusercontent.com";
    let tokenClient = null;

    function showStatus() {
      const el = document.getElementById("download-status");
      if (el) {
        el.style.display = "block";
      }
    }

    async function handleDirectDownload(event, url) {
      showStatus();
      // On mobile in iframe or restrictive webview, use Blob download fallback
      try {
        const res = await fetch(url);
        if (res.ok) {
          const blob = await res.blob();
          const blobUrl = window.URL.createObjectURL(blob);
          const a = document.createElement("a");
          a.href = blobUrl;
          a.download = url.replace("/", "");
          document.body.appendChild(a);
          a.click();
          document.body.removeChild(a);
          setTimeout(() => window.URL.revokeObjectURL(blobUrl), 10000);
        }
      } catch (err) {
        console.log("Blob fallback used normal link:", err);
      }
    }

    function copyDirectLink() {
      const fullUrl = window.location.origin + "/SmartStock.apk";
      if (navigator.clipboard) {
        navigator.clipboard.writeText(fullUrl).then(() => {
          alert("✅ Lien direct copié dans votre presse-papier !\n\nVous pouvez maintenant ouvrir Google Chrome sur votre téléphone et coller ce lien :\n\n" + fullUrl);
        }).catch(() => {
          prompt("Copiez ce lien direct et ouvrez-le dans Chrome :", fullUrl);
        });
      } else {
        prompt("Copiez ce lien direct et ouvrez-le dans Chrome :", fullUrl);
      }
    }

    function setDriveStatus(html, bgColor, textColor, borderColor) {
      const statusBox = document.getElementById("gdrive-status");
      if (statusBox) {
        statusBox.style.display = "block";
        statusBox.style.background = bgColor || "#E8F5E9";
        statusBox.style.color = textColor || "#1B5E20";
        statusBox.style.border = `1.5px solid ${borderColor || "#81C784"}`;
        statusBox.innerHTML = html;
      }
    }

    function saveToGoogleDrive() {
      const btn = document.getElementById("btn-save-gdrive");
      if (btn) btn.disabled = true;

      setDriveStatus("⏳ Connexion à votre compte Google Drive en cours...", "#E3F2FD", "#0D47A1", "#90CAF9");

      try {
        if (!tokenClient) {
          tokenClient = google.accounts.oauth2.initTokenClient({
            client_id: CLIENT_ID,
            scope: "https://www.googleapis.com/auth/drive.file",
            callback: async (tokenResponse) => {
              if (tokenResponse.error) {
                if (btn) btn.disabled = false;
                setDriveStatus("❌ Autorisation refusée : " + tokenResponse.error, "#FFEBEE", "#C62828", "#EF9A9A");
                return;
              }
              await uploadFilesToDrive(tokenResponse.access_token);
            }
          });
        }
        tokenClient.requestAccessToken({ prompt: "consent" });
      } catch (err) {
        if (btn) btn.disabled = false;
        setDriveStatus("⚠️ Veuillez patienter pendant le chargement du module Google...", "#FFF8E1", "#F57F17", "#FFE082");
      }
    }

    async function uploadFilesToDrive(accessToken) {
      const btn = document.getElementById("btn-save-gdrive");
      try {
        setDriveStatus("⏳ Téléversement de <strong>SmartStock.apk</strong> vers votre Google Drive en cours...", "#E8F5E9", "#1B5E20", "#81C784");

        const apkBlob = await (await fetch("/SmartStock.apk")).blob();
        const metadata = {
          name: "SmartStock.apk",
          mimeType: "application/vnd.android.package-archive"
        };

        const form = new FormData();
        form.append("metadata", new Blob([JSON.stringify(metadata)], { type: "application/json" }));
        form.append("file", apkBlob);

        const res = await fetch("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart", {
          method: "POST",
          headers: {
            "Authorization": `Bearer ${accessToken}`
          },
          body: form
        });

        if (!res.ok) {
          throw new Error("Erreur de transfert HTTP " + res.status);
        }

        const data = await res.json();
        const driveUrl = `https://drive.google.com/file/d/${data.id}/view`;

        setDriveStatus(
          `✅ <strong>SmartStock.apk a été enregistré avec succès dans votre Google Drive !</strong><br>` +
          `<a href="${driveUrl}" target="_blank" style="display: inline-block; margin-top: 8px; color: #0D47A1; font-weight: bold; text-decoration: underline;">` +
          `📂 Cliquer ici pour ouvrir dans Google Drive &rarr;</a>`,
          "#E8F5E9", "#1B5E20", "#81C784"
        );
      } catch (e) {
        setDriveStatus("❌ Échec de l'enregistrement dans Google Drive : " + e.message, "#FFEBEE", "#C62828", "#EF9A9A");
      } finally {
        if (btn) btn.disabled = false;
      }
    }
  </script>
</body>
</html>
"""

class FastDownloadHandler(http.server.BaseHTTPRequestHandler):
    def log_message(self, format, *args):
        print(f"[HTTP {self.command}] {args[0]} - Status: {args[1]}")

    def do_HEAD(self):
        self.handle_request(send_body=False)

    def do_GET(self):
        self.handle_request(send_body=True)

    def handle_request(self, send_body=True):
        parsed = urllib.parse.urlparse(self.path)
        path = parsed.path.strip("/")

        # Root route: serve the download portal
        if path == "" or path == "index.html":
            encoded = HTML_PAGE.encode("utf-8")
            self.send_response(200)
            self.send_header("Content-Type", "text/html; charset=utf-8")
            self.send_header("Content-Length", str(len(encoded)))
            self.send_header("Cache-Control", "no-cache, no-store, must-revalidate")
            self.end_headers()
            if send_body:
                self.wfile.write(encoded)
            return

        if path == "logo.png":
            logo_path = os.path.join(BASE_DIR, "app/src/main/res/drawable/img_app_logo.png")
            if os.path.isfile(logo_path):
                size = os.path.getsize(logo_path)
                self.send_response(200)
                self.send_header("Content-Type", "image/png")
                self.send_header("Content-Length", str(size))
                self.send_header("Cache-Control", "public, max-age=86400")
                self.end_headers()
                if send_body:
                    with open(logo_path, "rb") as f:
                        self.wfile.write(f.read())
                return

        # Handle file downloads
        target_name = os.path.basename(path)
        candidate_paths = [
            os.path.join(BASE_DIR, target_name),
            os.path.join(BASE_DIR, "download", target_name),
            os.path.join(BASE_DIR, path)
        ]

        file_to_serve = None
        for cand in candidate_paths:
            if os.path.isfile(cand):
                file_to_serve = cand
                break

        if not file_to_serve:
            self.send_response(404)
            self.send_header("Content-Type", "text/plain; charset=utf-8")
            self.end_headers()
            if send_body:
                self.wfile.write(b"Fichier introuvable.")
            return

        file_size = os.path.getsize(file_to_serve)
        mime_type, _ = mimetypes.guess_type(file_to_serve)
        if not mime_type:
            mime_type = "application/octet-stream"

        # HTTP Range header support for rock-solid downloads on Android DownloadManager / Chrome
        range_header = self.headers.get("Range")
        start = 0
        end = file_size - 1

        if range_header and range_header.startswith("bytes="):
            try:
                parts = range_header[6:].split("-")
                if parts[0]:
                    start = int(parts[0])
                if len(parts) > 1 and parts[1]:
                    end = int(parts[1])
                self.send_response(206)
                self.send_header("Content-Range", f"bytes {start}-{end}/{file_size}")
                content_length = end - start + 1
            except Exception:
                self.send_response(200)
                content_length = file_size
        else:
            self.send_response(200)
            content_length = file_size

        self.send_header("Content-Type", mime_type)
        self.send_header("Content-Length", str(content_length))
        self.send_header("Content-Disposition", f'attachment; filename="{target_name}"')
        self.send_header("Accept-Ranges", "bytes")
        self.send_header("Cache-Control", "public, max-age=3600")
        self.end_headers()

        if send_body:
            try:
                with open(file_to_serve, "rb") as f:
                    if start > 0:
                        f.seek(start)
                    remaining = content_length
                    while remaining > 0:
                        to_read = min(65536, remaining)
                        chunk = f.read(to_read)
                        if not chunk:
                            break
                        self.wfile.write(chunk)
                        remaining -= len(chunk)
            except (ConnectionResetError, BrokenPipeError):
                pass

class ThreadingTCPServer(socketserver.ThreadingMixIn, socketserver.TCPServer):
    allow_reuse_address = True
    daemon_threads = True

def run():
    print(f"Starting SmartStock Download Server on port {PORT}...")
    with ThreadingTCPServer(("0.0.0.0", PORT), FastDownloadHandler) as httpd:
        print(f"Serving HTTP on 0.0.0.0 port {PORT}...")
        httpd.serve_forever()

if __name__ == "__main__":
    run()

import os
import sys

def get_code(index: int) -> str:
    letter = chr(ord('A') + ((index * 7 + 3) % 26))
    return f"STK-{index:04d}-{letter}243"

# 1. Generate CSV
csv_path = "REGISTRE_5000_CODES_CONCEPTEUR.csv"
with open(csv_path, "w", encoding="utf-8") as f:
    f.write("Numero,Code_Activation,Duree_Validite_Jours,Cycle,Cle_Maitre_Bypass,Statut_Vente,Nom_Client_Boutique,Telephone_Client,Date_Vente,Concepteur_Auteur,Contact_Concepteur\n")
    for i in range(1, 5001):
        code = get_code(i)
        f.write(f'{i:04d},{code},30,1,"27081998@Ars",DISPONIBLE,"","","","Arsène KAPEND A KALEND","+243 977811446"\n')

print(f"Generated {csv_path} ({os.path.getsize(csv_path)} bytes)")

# 2. Generate TXT
txt_path = "REGISTRE_5000_CODES_CONCEPTEUR.txt"
with open(txt_path, "w", encoding="utf-8") as f:
    f.write("=" * 80 + "\n")
    f.write("SMARTSTOCK v1.1 - REGISTRE SECRET DES 5 000 CODES D'ACTIVATION HORS-LIGNE\n")
    f.write("DOCUMENT STRICTEMENT CONFIDENTIEL - EXCLUSIF AU CONCEPTEUR\n")
    f.write("=" * 80 + "\n\n")
    f.write("Auteur / Concepteur : Arsène KAPEND A KALEND\n")
    f.write("Téléphone / WhatsApp : +243 977811446\n")
    f.write("Email                : arsenekapendakalend@gmail.com\n")
    f.write("Localisation         : Kolwezi / Likasi / Bunkeya, RDC\n")
    f.write("Clé Maître (Bypass)  : 27081998@Ars (Accès Concepteur Illimité)\n")
    f.write("Validité par code    : +30 jours d'exploitation continue (1 mois)\n")
    f.write("Capacité du cycle    : 5 000 codes (= plus de 410 ans d'abonnements cumulés)\n")
    f.write("Principe             : 100% hors-ligne, validation mathématique circulaire (Buffer)\n")
    f.write("\n" + "=" * 80 + "\n")
    f.write("LISTE CHRONOLOGIQUE DES 5 000 CODES D'ACTIVATION (CYCLE 1)\n")
    f.write("Cochez la case [X] au stylo ou éditeur lors de la vente à un commerçant.\n")
    f.write("=" * 80 + "\n\n")
    
    for i in range(1, 5001):
        code = get_code(i)
        f.write(f"[ ] N° {i:04d} : {code}  |  Validité: +30 jours  |  Client: __________________  Date: ____/____/20__\n")

print(f"Generated {txt_path} ({os.path.getsize(txt_path)} bytes)")

# 3. Generate Multi-Page PDF 1.4
class SimplePdfWriter:
    def __init__(self):
        self.objects = []
        self.pages = []
        
    def add_object(self, content: bytes) -> int:
        self.objects.append(content)
        return len(self.objects)
        
    def add_page(self, stream_content: str, width=595, height=842):
        stream_bytes = stream_content.encode('latin1', 'replace')
        stream_obj_id = self.add_object(
            f"<< /Length {len(stream_bytes)} >>\nstream\n".encode('latin1') +
            stream_bytes +
            b"\nendstream"
        )
        self.pages.append((stream_obj_id, width, height))

    def write(self, filename: str):
        # We need font objects: F1 (Helvetica), F2 (Helvetica-Bold), F3 (Courier), F4 (Courier-Bold)
        f1_id = self.add_object(b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>")
        f2_id = self.add_object(b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>")
        f3_id = self.add_object(b"<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>")
        f4_id = self.add_object(b"<< /Type /Font /Subtype /Type1 /BaseFont /Courier-Bold /Encoding /WinAnsiEncoding >>")

        pages_id = len(self.objects) + 1
        page_obj_ids = []

        # Placeholder for pages object
        self.objects.append(b"") # will overwrite

        for stream_id, w, h in self.pages:
            page_content = (
                f"<< /Type /Page /Parent {pages_id} 0 R\n"
                f"/MediaBox [0 0 {w} {h}]\n"
                f"/Contents {stream_id} 0 R\n"
                f"/Resources << /Font << /F1 {f1_id} 0 R /F2 {f2_id} 0 R /F3 {f3_id} 0 R /F4 {f4_id} 0 R >> >>\n"
                f">>"
            ).encode('latin1')
            pid = self.add_object(page_content)
            page_obj_ids.append(pid)

        # Now fill pages object
        kids_str = " ".join(f"{pid} 0 R" for pid in page_obj_ids)
        pages_content = f"<< /Type /Pages /Kids [{kids_str}] /Count {len(page_obj_ids)} >>".encode('latin1')
        self.objects[pages_id - 1] = pages_content

        catalog_id = self.add_object(f"<< /Type /Catalog /Pages {pages_id} 0 R >>".encode('latin1'))

        # Write output file
        with open(filename, 'wb') as f:
            f.write(b"%PDF-1.4\n%\xe2\xe3\xcf\xd3\n")
            offsets = []
            for i, obj in enumerate(self.objects):
                offsets.append(f.tell())
                f.write(f"{i + 1} 0 obj\n".encode('latin1'))
                f.write(obj)
                f.write(b"\nendobj\n")

            startxref = f.tell()
            f.write(f"xref\n0 {len(self.objects) + 1}\n0000000000 65535 f \n".encode('latin1'))
            for off in offsets:
                f.write(f"{off:010d} 00000 n \n".encode('latin1'))

            f.write(f"trailer\n<< /Size {len(self.objects) + 1} /Root {catalog_id} 0 R >>\n".encode('latin1'))
            f.write(f"startxref\n{startxref}\n%%EOF\n".encode('latin1'))

def escape_pdf(text: str) -> str:
    return text.replace('\\', '\\\\').replace('(', '\\(').replace(')', '\\)')

pdf = SimplePdfWriter()

# COVER PAGE
cover = []
# Background top banner
cover.append("0.043 0.341 0.816 rg 0 740 595 102 re f")
cover.append("0.0 0.475 0.420 rg 0 730 595 10 re f")

# Title text
cover.append("BT /F2 22 Tf 1 1 1 rg 36 790 Td (SMARTSTOCK v1.1 - REGISTRE OFFICIEL) Tj ET")
cover.append("BT /F2 14 Tf 0.9 0.95 1 rg 36 765 Td (5 000 CODES D'ACTIVATION HORS-LIGNE & GESTION DES CYCLES) Tj ET")
cover.append("BT /F1 10 Tf 1 1 1 rg 36 747 Td (DOCUMENT STRICTEMENT RESERVE AU CONCEPTEUR DE L'APPLICATION) Tj ET")

# Designer box
cover.append("0.96 0.97 0.99 rg 36 550 523 160 re f")
cover.append("0.043 0.341 0.816 RG 1.5 w 36 550 523 160 re S")
cover.append("BT /F2 13 Tf 0.043 0.341 0.816 rg 50 685 Td (IDENTITE DU CONCEPTEUR & AUTEUR) Tj ET")
cover.append("BT /F2 11 Tf 0 0 0 rg 50 660 Td (Nom & Postnom :) Tj /F1 11 Tf 150 660 Td (Arsene KAPEND A KALEND) Tj ET")
cover.append("BT /F2 11 Tf 0 0 0 rg 50 640 Td (Contact WhatsApp :) Tj /F2 11 Tf 0.0 0.475 0.420 rg 150 640 Td (+243 977811446) Tj ET")
cover.append("BT /F2 11 Tf 0 0 0 rg 50 620 Td (Email Professionnel :) Tj /F1 11 Tf 0 0 0 rg 150 620 Td (arsenekapendakalend@gmail.com) Tj ET")
cover.append("BT /F2 11 Tf 0 0 0 rg 50 600 Td (Localisation :) Tj /F1 11 Tf 0 0 0 rg 150 600 Td (Kolwezi - Likasi - Bunkeya, RDC) Tj ET")
cover.append("BT /F2 11 Tf 0.8 0.1 0.1 rg 50 575 Td (Cle Maitre Bypass :) Tj /F4 12 Tf 0.8 0.1 0.1 rg 150 575 Td (27081998@Ars  [Acces Illimite Concepteur]) Tj ET")

# Guide Box
cover.append("0.98 0.98 0.98 rg 36 210 523 320 re f")
cover.append("0.7 0.7 0.7 RG 1 w 36 210 523 320 re S")
cover.append("BT /F2 13 Tf 0.0 0.475 0.420 rg 50 505 Td (PRINCIPE DE FONCTIONNEMENT ET MODE D'EMPLOI) Tj ET")

guide_lines = [
    "1. Architecture 100% Hors-Ligne :",
    "   L'application SmartStock fonctionne en autonomie totale sans aucune connexion Internet.",
    "   La validation des codes repose sur un algorithme cryptographique deterministe integre au code.",
    "",
    "2. Duree & Valeur de chaque code :",
    "   Chaque code d'activation prolonge la licence de la boutique de 30 jours calendaires.",
    "   La serie de 5 000 codes represente 150 000 jours d'exploitation, soit plus de 410 annees d'utilisation.",
    "",
    "3. Systeme Anti-Fraude & Invalidation Locale :",
    "   Chaque code valide est immediatement marque comme utilise dans la base locale du smartphone.",
    "   Un commercant ne peut reutiliser le meme code durant un meme cycle d'activation.",
    "",
    "4. Tampon Circulaire (Rotation des 5 000 Codes) :",
    "   Lorsque les 5 000 codes sont epuises ou que le 5000e code est valide, l'application bascule",
    "   automatiquement au Cycle 2, reinitialisant les 5 000 codes pour un nouveau cycle de 410 ans.",
    "",
    "5. Commercialisation par le Concepteur :",
    "   Lorsqu'un commercant vous contacte par WhatsApp ou telephone pour renouveler son abonnement mensuel :",
    "   - Verifiez son paiement (Airtel Money, M-Pesa, Orange Money, Cash).",
    "   - Communiquez-lui le code suivant dans le registre (Ex: STK-0001-K243).",
    "   - Cochez la case [X] au stylo sur ce registre et notez le nom du client et la date de remise."
]

y_pos = 485
for line in guide_lines:
    if line.startswith("1.") or line.startswith("2.") or line.startswith("3.") or line.startswith("4.") or line.startswith("5."):
        cover.append(f"BT /F2 9.5 Tf 0.043 0.341 0.816 rg 50 {y_pos} Td ({escape_pdf(line)}) Tj ET")
    else:
        cover.append(f"BT /F1 8.5 Tf 0.1 0.1 0.1 rg 50 {y_pos} Td ({escape_pdf(line)}) Tj ET")
    y_pos -= 13

# Footer warning
cover.append("0.99 0.95 0.95 rg 36 60 523 130 re f")
cover.append("0.8 0.2 0.2 RG 1 w 36 60 523 130 re S")
cover.append("BT /F2 11 Tf 0.8 0.1 0.1 rg 50 165 Td (AVERTISSEMENT DE CONFIDENTIALITE ABSOLUE) Tj ET")
warning_text = [
    "Ce registre contient les 5 000 cles de dechiffrement et la cle maitre supreme de l'application.",
    "Il est exclusivement destine a Arsene KAPEND A KALEND, auteur et concepteur de SmartStock.",
    "Ne jamais transmettre ce document PDF aux utilisateurs finaux, clients ou intermediaires.",
    "Toute distribution non autorisee de ce document compromet la rentabilite du modele d'abonnement.",
    "Signature de l'Auteur : Arsene KAPEND A KALEND   |   Fait a Kolwezi, RDC   |   Version 1.1 (Code 2)"
]
wy = 145
for wt in warning_text:
    cover.append(f"BT /F1 8 Tf 0.2 0.2 0.2 rg 50 {wy} Td ({escape_pdf(wt)}) Tj ET")
    wy -= 16

pdf.add_page("\n".join(cover))

# 50 PAGES OF CODES (100 codes per page = 4 cols x 25 rows)
total_codes = 5000
codes_per_page = 100
num_pages = total_codes // codes_per_page

for page_idx in range(num_pages):
    start_num = page_idx * codes_per_page + 1
    end_num = (page_idx + 1) * codes_per_page
    page_num = page_idx + 2 # page 1 was cover
    
    p = []
    # Header banner
    p.append("0.043 0.341 0.816 rg 36 805 523 24 re f")
    p.append(f"BT /F2 10 Tf 1 1 1 rg 45 813 Td (SMARTSTOCK v1.1 - REGISTRE DU CONCEPTEUR  |  Page {page_num}/51) Tj ET")
    p.append(f"BT /F2 9.5 Tf 1 1 1 rg 410 813 Td (Codes N° {start_num:04d} a {end_num:04d} / 5000) Tj ET")
    
    # Subheader info
    p.append("0.96 0.97 0.99 rg 36 785 523 16 re f")
    p.append(f"BT /F1 8 Tf 0.2 0.2 0.2 rg 45 789 Td (Auteur: Arsene KAPEND (+243 977811446)  |  Chaque code = +30 Jours d'utilisation  |  Cycle 1) Tj ET")
    
    # 4 columns of 25 rows
    # Col widths: 125 each, spacing 8 -> 4 * 125 + 3 * 8 = 524
    col_w = 125
    col_spacing = 8
    start_x = 36
    top_y = 765
    row_h = 24.5
    
    for row in range(25):
        y = top_y - (row * row_h)
        for col in range(4):
            idx = start_num + (col * 25) + row
            if idx > total_codes:
                continue
            x = start_x + (col * (col_w + col_spacing))
            code = get_code(idx)
            
            # Draw cell box
            bg_color = "0.98 0.98 0.99" if (row % 2 == 0) else "1.0 1.0 1.0"
            p.append(f"{bg_color} rg {x} {y - row_h + 3} {col_w} {row_h - 2} re f")
            p.append(f"0.85 0.85 0.85 RG 0.5 w {x} {y - row_h + 3} {col_w} {row_h - 2} re S")
            
            # Checkbox
            p.append(f"0.4 0.4 0.4 RG 0.8 w {x + 4} {y - 12} 8 8 re S")
            
            # Index
            p.append(f"BT /F2 7.5 Tf 0.2 0.2 0.2 rg {x + 16} {y - 7} Td (N°{idx:04d}) Tj ET")
            
            # Code in Courier Bold
            p.append(f"BT /F4 8 Tf 0.043 0.341 0.816 rg {x + 16} {y - 17} Td ({code}) Tj ET")
            
            # Days tag
            p.append(f"BT /F1 6.5 Tf 0.0 0.475 0.420 rg {x + 95} {y - 7} Td (+30j) Tj ET")
            
    # Page Footer
    p.append("0.8 0.8 0.8 RG 0.5 w 36 25 523 0.5 re S")
    p.append(f"BT /F1 7.5 Tf 0.4 0.4 0.4 rg 36 15 Td (SmartStock v1.1  -  Document Strictement Confidentiel Concepteur  -  Cle Maitre: 27081998@Ars  -  Page {page_num} sur 51) Tj ET")
    p.append(f"BT /F2 7.5 Tf 0.043 0.341 0.816 rg 450 15 Td (Arsene KAPEND A KALEND) Tj ET")
    
    pdf.add_page("\n".join(p))

pdf_filename = "REGISTRE_OFFICIEL_5000_CODES_CONCEPTEUR.pdf"
pdf.write(pdf_filename)
print(f"Generated {pdf_filename} ({os.path.getsize(pdf_filename)} bytes, {len(pdf.pages)} pages)")

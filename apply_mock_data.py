import re

with open('sql/schemaV3.sql', 'r', encoding='utf-8') as f:
    content = f.read()

with open('mock_data.sql', 'r', encoding='utf-8') as f:
    mock_data = f.read()

pattern = r"-- Usuarios\nINSERT INTO usuario.*?-- =========================================\n-- AJUSTE DE SECUENCIAS"
replacement = mock_data + "\n-- =========================================\n-- AJUSTE DE SECUENCIAS"

new_content = re.sub(pattern, replacement, content, flags=re.DOTALL)

if "SELECT setval('cita_id_cita_seq'" not in new_content:
    new_content = new_content.replace(
        "SELECT setval('horario_id_horario_seq', (SELECT MAX(id_horario) FROM horario));",
        "SELECT setval('horario_id_horario_seq', (SELECT MAX(id_horario) FROM horario));\nSELECT setval('cita_id_cita_seq', (SELECT MAX(id_cita) FROM cita));"
    )

with open('sql/schemaV3.sql', 'w', encoding='utf-8') as f:
    f.write(new_content)

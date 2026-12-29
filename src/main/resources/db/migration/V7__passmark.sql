-- Média pública do PassMark de cada processador (CPU Mark) e placa de vídeo (G3D Mark),
-- lida em 29/12/2026. Serve só para a sugestão por orçamento saber qual peça é mais forte;
-- não é nota nem previsão de FPS. Os links estão em docs/fontes.md.

ALTER TABLE pecas ADD COLUMN passmark INTEGER;

UPDATE pecas SET passmark = 19510 WHERE codigo = 'core-i5-12400f';
UPDATE pecas SET passmark = 19612 WHERE codigo = 'ryzen-5-5600g';
UPDATE pecas SET passmark = 26535 WHERE codigo = 'ryzen-7-5700x';
UPDATE pecas SET passmark = 26961 WHERE codigo = 'ryzen-5-7600';
UPDATE pecas SET passmark = 29998 WHERE codigo = 'ryzen-5-9600x';
UPDATE pecas SET passmark = 34284 WHERE codigo = 'ryzen-7-7800x3d';
UPDATE pecas SET passmark = 38302 WHERE codigo = 'core-i5-14600k';

UPDATE pecas SET passmark = 10740 WHERE codigo = 'msi-rtx-3050-ventus'; -- a de 6 GB
UPDATE pecas SET passmark = 14068 WHERE codigo = 'gigabyte-rtx-2060';
UPDATE pecas SET passmark = 16450 WHERE codigo = 'asus-rx-6600-xt';
UPDATE pecas SET passmark = 16692 WHERE codigo = 'zotac-rtx-3060';
UPDATE pecas SET passmark = 22056 WHERE codigo = 'msi-rtx-3070-ventus';
UPDATE pecas SET passmark = 22642 WHERE codigo = 'pny-rtx-5060-ti';     -- a de 16 GB
UPDATE pecas SET passmark = 26852 WHERE codigo = 'gigabyte-rtx-4070-aero';
UPDATE pecas SET passmark = 26941 WHERE codigo = 'sapphire-rx-9070-xt';
UPDATE pecas SET passmark = 31469 WHERE codigo = 'sapphire-rx-7900-xtx';

ALTER TABLE pecas ADD CONSTRAINT pecas_com_passmark CHECK (
    tipo NOT IN ('PROCESSADOR', 'PLACA_DE_VIDEO') OR (passmark IS NOT NULL AND passmark > 0)
);

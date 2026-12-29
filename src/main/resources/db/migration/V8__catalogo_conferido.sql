-- Catálogo conferido nos sites das fabricantes em 29/12/2026. Os links estão em docs/fontes.md.

-- Quantas ventoinhas cabem no gabinete, contando as que já vêm nele.
ALTER TABLE pecas ADD COLUMN ventoinhas_maximo INTEGER;

UPDATE pecas SET ventoinhas_maximo = 6 WHERE codigo = 'cooler-master-q300l';
UPDATE pecas SET ventoinhas_maximo = 6 WHERE codigo = 'fractal-focus-g';
UPDATE pecas SET ventoinhas_maximo = 6 WHERE codigo = 'kolink-observatory-rgb';
UPDATE pecas SET ventoinhas_maximo = 8 WHERE codigo = 'corsair-780t'; -- mantendo as de 140 mm que vêm na frente
UPDATE pecas SET ventoinhas_maximo = 9 WHERE codigo = 'lian-li-o11-dynamic';
UPDATE pecas SET ventoinhas_maximo = 10 WHERE codigo = 'lian-li-o11-dynamic-xl';

-- A fonte mínima que a NVIDIA ou a AMD pede para um PC com a placa.
ALTER TABLE pecas ADD COLUMN fonte_minima_watts INTEGER;

UPDATE pecas SET fonte_minima_watts = 300 WHERE codigo = 'msi-rtx-3050-ventus';
UPDATE pecas SET fonte_minima_watts = 500 WHERE codigo = 'gigabyte-rtx-2060';
UPDATE pecas SET fonte_minima_watts = 500 WHERE codigo = 'asus-rx-6600-xt';
UPDATE pecas SET fonte_minima_watts = 550 WHERE codigo = 'zotac-rtx-3060';
UPDATE pecas SET fonte_minima_watts = 600 WHERE codigo = 'pny-rtx-5060-ti';
UPDATE pecas SET fonte_minima_watts = 650 WHERE codigo = 'msi-rtx-3070-ventus';
UPDATE pecas SET fonte_minima_watts = 650 WHERE codigo = 'gigabyte-rtx-4070-aero';
UPDATE pecas SET fonte_minima_watts = 750 WHERE codigo = 'sapphire-rx-9070-xt';
UPDATE pecas SET fonte_minima_watts = 800 WHERE codigo = 'sapphire-rx-7900-xtx';

ALTER TABLE pecas ADD CONSTRAINT pecas_conferidas CHECK (
    (tipo <> 'GABINETE' OR (ventoinhas_maximo IS NOT NULL AND ventoinhas_maximo >= ventoinhas))
    AND (tipo <> 'PLACA_DE_VIDEO' OR (fonte_minima_watts IS NOT NULL AND fonte_minima_watts > 0))
);

-- A foto mostra o modelo de 500 GB, e o catálogo dizia 1 TB.
UPDATE pecas SET nome = '970 EVO Plus 500 GB', capacidade_gb = 500 WHERE codigo = 'samsung-970-evo-plus';

-- A foto é da edição da Razer, que tem as mesmas medidas da comum.
UPDATE pecas SET nome = 'O11 Dynamic Razer Edition' WHERE codigo = 'lian-li-o11-dynamic';

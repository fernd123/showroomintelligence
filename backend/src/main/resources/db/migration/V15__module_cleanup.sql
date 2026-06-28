-- Elimina los módulos que ya no existen en el enum PremiumModule
DELETE FROM module_state WHERE module IN ('HEATMAPS', 'MOTION_SENSORS', 'AR');

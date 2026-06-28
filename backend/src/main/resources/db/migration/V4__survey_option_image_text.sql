-- La imagen de respuesta de la encuesta puede llegar como data-URI base64: necesita tipo texto.
alter table survey_options alter column image_url type text;

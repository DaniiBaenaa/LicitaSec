import api from './api';

export const MAX_DOCUMENTO_BYTES = 10 * 1024 * 1024; 

export async function subirDocumento(expedienteId, archivo) {
  const formData = new FormData();
  formData.append('archivo', archivo);

  const response = await api.post(
    `/expedientes/${expedienteId}/documentos`,
    formData
  );
  return response.data;
}

export async function getDocumentosExpediente(expedienteId) {
  const response = await api.get(`/expedientes/${expedienteId}/documentos`);
  return response.data;
}

function extraerNombreArchivo(contentDisposition, fallbackNombre) {
  let nombre = fallbackNombre || 'documento.pdf';
  if (contentDisposition) {
    const utf8Match = contentDisposition.match(/filename\*=UTF-8''([^;]+)/i);
    if (utf8Match && utf8Match[1]) {
      try {
        nombre = decodeURIComponent(utf8Match[1]);
      } catch {
        nombre = utf8Match[1];
      }
    } else {
      const asciiMatch = contentDisposition.match(/filename="?([^";]+)"?/i);
      if (asciiMatch && asciiMatch[1]) {
        nombre = asciiMatch[1];
      }
    }
  }
  return nombre.replace(/[\\/:*?"<>|]/g, '_').trim() || 'documento.pdf';
}

export async function descargarDocumento(documentoId, nombreOriginal) {
  try {
    const response = await api.get(`/documentos/${documentoId}/descarga`, {
      responseType: 'blob',
    });

    const contentDisposition = response.headers['content-disposition'];
    const nombreSeguro = extraerNombreArchivo(contentDisposition, nombreOriginal);

    const blob = new Blob([response.data], { type: 'application/pdf' });
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = nombreSeguro;
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  } catch (error) {
    if (error.response?.data instanceof Blob) {
      try {
        const texto = await error.response.data.text();
        error.response.data = JSON.parse(texto);
      } catch (parseError) {
        void parseError;
      }
    }
    throw error;
  }
}
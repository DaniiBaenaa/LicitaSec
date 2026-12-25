
function ConvocatoriaCard({ convocatoria }) {
  const {
    titulo,
    descripcion,
    presupuestoMax,
    fechaLimite,
    estado,
  } = convocatoria;

  const presupuesto = new Intl.NumberFormat('es-ES', {
    style: 'currency',
    currency: 'EUR',
  }).format(presupuestoMax);

  const fecha = new Date(fechaLimite)
    .toLocaleDateString('es-ES');

  return (
    <article className="convocatoria-card">
      <div className="card-header">
        <h3>{titulo}</h3>
        <span className="estado">{estado}</span>
      </div>

      <p className="descripcion">{descripcion}</p>

      <div className="card-details">
        <div>
          <span>Presupuesto máximo</span>
          <strong>{presupuesto}</strong>
        </div>

        <div>
          <span>Fecha límite</span>
          <strong>{fecha}</strong>
        </div>
      </div>
    </article>
  );
}

export default ConvocatoriaCard;

export default function LeadTable({ leads }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Lead</th>
            <th>Telefone</th>
            <th>Valor desejado</th>
            <th>Capacidade</th>
            <th>Score</th>
            <th>Classificação</th>
            <th>Resumo</th>
          </tr>
        </thead>
        <tbody>
          {leads.map(lead => (
            <tr key={lead.leadId}>
              <td>{lead.leadName}</td>
              <td>{lead.phone}</td>
              <td>R$ {lead.desiredPropertyValue}</td>
              <td>R$ {lead.estimatedCapacity}</td>
              <td>{lead.score}</td>
              <td><span className={`badge ${lead.classification.toLowerCase()}`}>{lead.classification}</span></td>
              <td>{lead.summary}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

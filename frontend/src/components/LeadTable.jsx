import { useEffect, useMemo, useState } from 'react'

export default function LeadTable({ leads }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Lead</th>
            <th>Telefone</th>
            <th>Serasa OCR</th>
            <th>Valor desejado</th>
            <th>Capacidade</th>
            <th>Score</th>
            <th>Classificação</th>
            <th>Anexos</th>
            <th>Resumo</th>
          </tr>
        </thead>
        <tbody>
          {leads.map(lead => (
            <tr key={lead.leadId}>
              <td>{lead.leadName}</td>
              <td>{lead.phone}</td>
              <td>{lead.serasaScore ?? '-'}</td>
              <td>R$ {lead.desiredPropertyValue}</td>
              <td>R$ {lead.estimatedCapacity}</td>
              <td>{lead.score}</td>
              <td><span className={`badge ${lead.classification.toLowerCase()}`}>{lead.classification}</span></td>
              <td><AttachmentGallery attachments={lead.attachments || []} /></td>
              <td>{lead.summary}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

function AttachmentGallery({ attachments }) {
  const imageAttachments = useMemo(
    () => attachments.filter(att => att?.contentType?.startsWith('image/') && att?.base64Data),
    [attachments]
  )
  const otherAttachments = useMemo(
    () => attachments.filter(att => !att?.contentType?.startsWith('image/')),
    [attachments]
  )
  const [index, setIndex] = useState(0)

  useEffect(() => {
    setIndex(0)
  }, [imageAttachments.length])

  if (!attachments.length) {
    return '-'
  }

  const currentImage = imageAttachments[index]
  const canNavigateImages = imageAttachments.length > 1

  return (
    <div className="attachment-gallery">
      {currentImage ? (
        <>
          <div className="gallery-frame">
            <img
              src={`data:${currentImage.contentType};base64,${currentImage.base64Data}`}
              alt={currentImage.fileName || currentImage.type}
            />
          </div>
          <div className="gallery-controls">
            <button
              type="button"
              className="ghost gallery-btn"
              onClick={() => setIndex(prev => (prev - 1 + imageAttachments.length) % imageAttachments.length)}
              disabled={!canNavigateImages}
            >
              Anterior
            </button>
            <span>{index + 1}/{imageAttachments.length}</span>
            <button
              type="button"
              className="ghost gallery-btn"
              onClick={() => setIndex(prev => (prev + 1) % imageAttachments.length)}
              disabled={!canNavigateImages}
            >
              Proxima
            </button>
          </div>
          <small className="gallery-meta">
            {currentImage.type}
            {(currentImage.extractedConsortium || currentImage.extractedBank) ? ` - ${currentImage.extractedConsortium || currentImage.extractedBank}` : ''}
          </small>
        </>
      ) : (
        <small className="gallery-meta">Sem imagem para preview.</small>
      )}

      {otherAttachments.length > 0 && (
        <div className="attachment-docs">
          {otherAttachments.map((attachment) => (
            <small key={attachment.attachmentId}>
              {attachment.type}: {attachment.fileName || 'arquivo anexado'}
            </small>
          ))}
        </div>
      )}
    </div>
  )
}

import { useEffect, useMemo, useState } from 'react'

const statusOptions = [
  { key: 'ALL', label: 'Todos' },
  { key: 'HIGH', label: 'HIGH' },
  { key: 'MEDIUM', label: 'MEDIUM' },
  { key: 'LOW', label: 'LOW' }
]

export default function BrokerLeadCards({ leads }) {
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [previewImage, setPreviewImage] = useState(null)

  const counts = useMemo(() => {
    const high = leads.filter(lead => lead.classification === 'HIGH').length
    const medium = leads.filter(lead => lead.classification === 'MEDIUM').length
    const low = leads.filter(lead => lead.classification === 'LOW').length
    return { ALL: leads.length, HIGH: high, MEDIUM: medium, LOW: low }
  }, [leads])

  const filteredLeads = useMemo(() => {
    if (statusFilter === 'ALL') return leads
    return leads.filter(lead => lead.classification === statusFilter)
  }, [leads, statusFilter])

  return (
    <>
      <section className="broker-lead-hub">
        <div className="broker-lead-toolbar">
          <h2>Leads qualificados</h2>
          <div className="broker-filter-pills">
            {statusOptions.map((option) => (
              <button
                type="button"
                key={option.key}
                className={`broker-filter-pill ${statusFilter === option.key ? 'active' : ''}`}
                onClick={() => setStatusFilter(option.key)}
              >
                <span>{option.label}</span>
                <strong>{counts[option.key]}</strong>
              </button>
            ))}
          </div>
        </div>

        {filteredLeads.length === 0 ? (
          <article className="broker-empty-state">
            <h3>Nenhum lead para este filtro</h3>
            <p>Altere o filtro acima para visualizar todos os leads recebidos.</p>
          </article>
        ) : (
          <div className="broker-lead-grid">
            {filteredLeads.map((lead, index) => (
              <LeadCard
                key={lead.leadId}
                lead={lead}
                index={index}
                onOpenImagePreview={setPreviewImage}
              />
            ))}
          </div>
        )}
      </section>

      {previewImage && (
        <ImagePreviewModal
          image={previewImage}
          onClose={() => setPreviewImage(null)}
        />
      )}
    </>
  )
}

function LeadCard({ lead, index, onOpenImagePreview }) {
  const whatsappNumber = normalizeBrazilPhoneForWhatsApp(lead.phone)
  const whatsappUrl = whatsappNumber ? `https://wa.me/55${whatsappNumber}` : null
  const attachments = Array.isArray(lead.attachments) ? lead.attachments : []

  return (
    <article className="lead-card" style={{ animationDelay: `${index * 70}ms` }}>
      <header className="lead-card-head">
        <div>
          <h3>{lead.leadName}</h3>
          <p>{lead.phone || 'Telefone nao informado'}</p>
        </div>
        <div className="lead-score-chip">
          <strong>{lead.score}</strong>
          <small>score</small>
        </div>
      </header>

      <div className="lead-card-badges">
        <span className={`badge ${String(lead.classification || '').toLowerCase()}`}>{lead.classification}</span>
        <span className="metric-chip">Serasa OCR: {lead.serasaScore ?? '-'}</span>
      </div>

      <div className="lead-card-metrics">
        <Metric label="Valor desejado" value={formatBrlValue(lead.desiredPropertyValue)} />
        <Metric label="Capacidade" value={formatBrlValue(lead.estimatedCapacity)} />
        <Metric label="Anexos" value={String(attachments.length)} />
      </div>

      <CardAttachmentPanel attachments={attachments} onOpenImagePreview={onOpenImagePreview} />

      <p className="lead-summary">{lead.summary}</p>

      <div className="lead-card-actions">
        {whatsappUrl ? (
          <a href={whatsappUrl} target="_blank" rel="noreferrer" className="whatsapp-cta">
            <WhatsAppIcon />
            <span>Chamar no WhatsApp</span>
          </a>
        ) : (
          <span className="hint">Telefone indisponivel para WhatsApp</span>
        )}
      </div>
    </article>
  )
}

function CardAttachmentPanel({ attachments, onOpenImagePreview }) {
  const imageAttachments = useMemo(
    () => attachments.filter((att) => att?.contentType?.startsWith('image/') && att?.base64Data),
    [attachments]
  )
  const documentAttachments = useMemo(
    () => attachments.filter((att) => !att?.contentType?.startsWith('image/')),
    [attachments]
  )
  const [index, setIndex] = useState(0)

  useEffect(() => {
    setIndex(0)
  }, [imageAttachments.length])

  const current = imageAttachments[index] || null
  const hasMany = imageAttachments.length > 1

  return (
    <div className="card-media-slot">
      <div className="card-carousel">
        {current ? (
          <button
            type="button"
            className="card-carousel-image-btn"
            onClick={() => onOpenImagePreview({
              src: `data:${current.contentType};base64,${current.base64Data}`,
              alt: current.fileName || current.type || 'Anexo do lead'
            })}
          >
            <img
              src={`data:${current.contentType};base64,${current.base64Data}`}
              alt={current.fileName || current.type}
            />
          </button>
        ) : (
          <div className="card-carousel-empty">
            <span>Sem imagem anexada</span>
          </div>
        )}
        <div className="card-carousel-controls">
          <button
            type="button"
            className="ghost"
            onClick={() => setIndex(prev => (prev - 1 + imageAttachments.length) % imageAttachments.length)}
            disabled={!hasMany}
          >
            Anterior
          </button>
          <span>{current ? `${index + 1}/${imageAttachments.length}` : '0/0'}</span>
          <button
            type="button"
            className="ghost"
            onClick={() => setIndex(prev => (prev + 1) % imageAttachments.length)}
            disabled={!hasMany}
          >
            Proxima
          </button>
        </div>
      </div>

      {documentAttachments.length > 0 && (
        <div className="card-doc-list">
          {documentAttachments.map((attachment) => {
            const isPdf = attachment?.contentType === 'application/pdf'
            return (
              <button
                key={attachment.attachmentId}
                type="button"
                className="card-doc-link"
                onClick={() => openAttachmentInNewTab(attachment)}
                disabled={!attachment?.base64Data}
              >
                <strong>{isPdf ? 'PDF' : 'Documento'}</strong>
                <span>{attachment.fileName || attachment.type || 'arquivo anexado'}</span>
              </button>
            )
          })}
        </div>
      )}
    </div>
  )
}

function ImagePreviewModal({ image, onClose }) {
  useEffect(() => {
    const onKeyDown = (event) => {
      if (event.key === 'Escape') onClose()
    }
    window.addEventListener('keydown', onKeyDown)
    return () => window.removeEventListener('keydown', onKeyDown)
  }, [onClose])

  return (
    <div className="image-modal-backdrop" onClick={onClose}>
      <div className="image-modal" onClick={(event) => event.stopPropagation()}>
        <button type="button" className="image-modal-close ghost" onClick={onClose}>
          Fechar
        </button>
        <img src={image.src} alt={image.alt} />
        <small>{image.alt}</small>
      </div>
    </div>
  )
}

function Metric({ label, value }) {
  return (
    <div className="metric-card">
      <small>{label}</small>
      <strong>{value}</strong>
    </div>
  )
}

function formatBrlValue(value) {
  const numeric = Number(value)
  if (Number.isNaN(numeric)) return 'R$ -'
  return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(numeric)
}

function normalizeBrazilPhoneForWhatsApp(phone) {
  const digits = String(phone || '').replace(/\D/g, '')
  if (!digits) return ''
  if (digits.startsWith('55')) {
    return digits.slice(2)
  }
  return digits
}

function openAttachmentInNewTab(attachment) {
  if (!attachment?.base64Data) return

  try {
    const binary = window.atob(attachment.base64Data)
    const bytes = new Uint8Array(binary.length)
    for (let i = 0; i < binary.length; i += 1) {
      bytes[i] = binary.charCodeAt(i)
    }
    const blob = new Blob([bytes], { type: attachment.contentType || 'application/octet-stream' })
    const blobUrl = URL.createObjectURL(blob)
    window.open(blobUrl, '_blank', 'noopener,noreferrer')
    window.setTimeout(() => URL.revokeObjectURL(blobUrl), 60_000)
  } catch {
    // Evita quebrar o dashboard se houver anexo com dados invalidos.
  }
}

function WhatsAppIcon() {
  return (
    <svg viewBox="0 0 24 24" aria-hidden="true">
      <path
        fill="currentColor"
        d="M20.52 3.48A11.86 11.86 0 0 0 12.09 0C5.44 0 .03 5.41.03 12.06c0 2.13.56 4.21 1.62 6.05L0 24l6.04-1.58a12.03 12.03 0 0 0 6.03 1.64h.01c6.65 0 12.06-5.41 12.06-12.06 0-3.22-1.25-6.24-3.62-8.52ZM12.08 21.9h-.01a9.9 9.9 0 0 1-5.04-1.38l-.36-.21-3.58.94.96-3.49-.23-.36a9.9 9.9 0 0 1-1.53-5.34C2.29 6.62 6.63 2.29 12.08 2.29c2.65 0 5.14 1.03 7.01 2.91a9.84 9.84 0 0 1 2.9 6.99c0 5.44-4.43 9.71-9.9 9.71Zm5.43-7.42c-.3-.15-1.78-.87-2.06-.97-.28-.1-.48-.15-.68.15-.2.3-.78.97-.95 1.17-.18.2-.35.22-.65.07-.3-.15-1.27-.47-2.41-1.5-.89-.79-1.49-1.78-1.66-2.08-.18-.3-.02-.46.13-.61.14-.14.3-.35.45-.52.15-.17.2-.3.3-.5.1-.2.05-.38-.02-.52-.08-.15-.68-1.63-.93-2.23-.24-.58-.48-.5-.68-.5h-.58c-.2 0-.52.08-.79.38-.27.3-1.03 1.01-1.03 2.45 0 1.44 1.05 2.83 1.19 3.03.15.2 2.07 3.16 5.02 4.43.7.3 1.25.48 1.67.62.7.22 1.34.19 1.84.12.56-.08 1.78-.73 2.03-1.43.25-.7.25-1.3.17-1.43-.08-.12-.28-.2-.58-.35Z"
      />
    </svg>
  )
}

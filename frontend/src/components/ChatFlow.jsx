import { useMemo } from 'react'

const capitalOptions = [
  { label: 'Recursos próprios (à vista)', value: 'OWN_FUNDS' },
  { label: 'Carta de crédito pré-aprovada', value: 'PRE_APPROVED_CREDIT' },
  { label: 'Financiamento', value: 'FINANCING' }
]

export default function ChatFlow({ step, values, onChange, onNext, loading, onUpload }) {
  const progress = useMemo(() => Math.round(((step + 1) / 7) * 100), [step])

  return (
    <div className="chat-shell">
      <div className="progress"><span style={{ width: `${progress}%` }} /></div>

      {step === 0 && (
        <Bubble bot>
          <p>Vamos entender seu perfil para te mostrar imóveis ideais.</p>
          <button onClick={onNext}>Começar</button>
        </Bubble>
      )}

      {step === 1 && (
        <Bubble bot>
          <p>Primeiro, me conta seus dados básicos para agilizar seu atendimento.</p>
          <input placeholder="Seu nome" value={values.name || ''} onChange={e => onChange('name', e.target.value)} />
          <input placeholder="Telefone" value={values.phone || ''} onChange={e => onChange('phone', e.target.value)} />
          <button disabled={!values.name || !values.phone} onClick={onNext}>Continuar</button>
        </Bubble>
      )}

      {step === 2 && (
        <Bubble bot>
          <p>Perfeito! Agora sobre o imóvel ideal:</p>
          <input placeholder="Tipo de imóvel" value={values.propertyType || ''} onChange={e => onChange('propertyType', e.target.value)} />
          <input placeholder="Local desejado" value={values.desiredLocation || ''} onChange={e => onChange('desiredLocation', e.target.value)} />
          <input placeholder="Valor pretendido" type="number" value={values.desiredPropertyValue || ''} onChange={e => onChange('desiredPropertyValue', e.target.value)} />
          <button disabled={!values.desiredPropertyValue} onClick={onNext}>Continuar</button>
        </Bubble>
      )}

      {step === 3 && (
        <Bubble bot>
          <p>Como você planeja comprar o imóvel?</p>
          {capitalOptions.map(op => (
            <button className="ghost" key={op.value} onClick={() => onChange('capitalSource', op.value)}>{op.label}</button>
          ))}
          {values.capitalSource && <button onClick={onNext}>Avançar</button>}
        </Bubble>
      )}

      {step === 4 && (
        <Bubble bot>
          <p>Ótimo! Isso ajuda a encontrar imóveis ideais para seu momento.</p>
          {values.capitalSource === 'OWN_FUNDS' && (
            <input type="number" placeholder="Valor disponível" value={values.availableOwnFunds || ''} onChange={e => onChange('availableOwnFunds', e.target.value)} />
          )}
          {values.capitalSource === 'PRE_APPROVED_CREDIT' && (
            <input type="number" placeholder="Valor da carta de crédito" value={values.preApprovedCreditValue || ''} onChange={e => onChange('preApprovedCreditValue', e.target.value)} />
          )}
          {values.capitalSource === 'FINANCING' && (
            <>
              <input type="number" placeholder="Renda familiar bruta" value={values.grossFamilyIncome || ''} onChange={e => onChange('grossFamilyIncome', e.target.value)} />
              <input type="number" placeholder="Valor de entrada" value={values.downPayment || ''} onChange={e => onChange('downPayment', e.target.value)} />
            </>
          )}
          <button onClick={onNext}>Continuar</button>
        </Bubble>
      )}

      {step === 5 && (
        <Bubble bot>
          <p>Se puder, envie prints para acelerar sua análise (opcional).</p>
          <label>Score Serasa <input type="file" onChange={e => onUpload('SERASA_SCREENSHOT', e.target.files?.[0])} /></label>
          <label>Pré-aprovação bancária <input type="file" onChange={e => onUpload('FINANCING_PROOF', e.target.files?.[0])} /></label>
          <button onClick={onNext}>Finalizar análise</button>
        </Bubble>
      )}

      {step === 6 && (
        <Bubble bot>
          <p>Um especialista da imobiliária vai te atender com opções compatíveis com seu perfil.</p>
          {loading && <small>Processando sua qualificação...</small>}
          {!loading && <small>Qualificação concluída. Obrigado!</small>}
        </Bubble>
      )}
    </div>
  )
}

function Bubble({ children, bot }) {
  return <div className={`bubble ${bot ? 'bot' : 'user'}`}>{children}</div>
}

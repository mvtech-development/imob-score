import { useMemo } from 'react'
import { formatCurrencyBRLInput, hasExactDigits, maskPhoneBR, parseCurrencyBRL } from '../utils/formatters'
import { getLocationSuggestions } from '../utils/locationSuggestions'

const capitalOptions = [
  { label: 'Recursos proprios (a vista)', value: 'OWN_FUNDS' },
  { label: 'Carta de credito contemplada', value: 'PRE_APPROVED_CREDIT' },
  { label: 'Financiamento', value: 'FINANCING' }
]

const propertyTypeOptions = [
  'Casa',
  'Apartamento',
  'Chacara',
  'Imoveis Comerciais',
  'Outro'
]

export default function ChatFlow({ step, values, onChange, onNext, onPrev, loading, onUpload }) {
  const progress = useMemo(() => Math.round(((step + 1) / 7) * 100), [step])
  const customPropertyType = values.propertyType === 'OUTRO' ? values.propertyTypeOther?.trim() : ''
  const locationSuggestions = useMemo(
    () => getLocationSuggestions(values.desiredLocation, 10),
    [values.desiredLocation]
  )
  const desiredValue = parseCurrencyBRL(values.desiredPropertyValue) || 0
  const letterValue = parseCurrencyBRL(values.preApprovedCreditValue) || 0
  const hasLetterShortfall = values.capitalSource === 'PRE_APPROVED_CREDIT'
    && desiredValue > 0
    && letterValue > 0
    && letterValue < desiredValue
  const letterShortfall = Math.max(desiredValue - letterValue, 0)
  const effectiveCapitalSource = resolveEffectiveCapitalSource(values)
  const preApprovedFlow = effectiveCapitalSource === 'PRE_APPROVED_CREDIT'
    || effectiveCapitalSource === 'PRE_APPROVED_CREDIT_PLUS_FINANCING'
  const financingFlow = effectiveCapitalSource === 'FINANCING'
    || effectiveCapitalSource === 'PRE_APPROVED_CREDIT_PLUS_FINANCING'
  const canContinueStep2 = Boolean(
    values.desiredLocation?.trim() &&
    values.desiredPropertyValue &&
    (values.propertyType && values.propertyType !== 'OUTRO' ? true : customPropertyType)
  )

  const canContinueStep4 = useMemo(() => {
    if (values.capitalSource === 'OWN_FUNDS') {
      return Boolean(values.availableOwnFunds)
    }
    if (values.capitalSource === 'PRE_APPROVED_CREDIT') {
      if (!values.preApprovedCreditValue) return false
      if (!hasLetterShortfall) return true
      if (!values.preApprovedGapStrategy) return false
      if (values.preApprovedGapStrategy === 'OWN_FUNDS') {
        const ownFunds = parseCurrencyBRL(values.availableOwnFunds) || 0
        return ownFunds >= letterShortfall
      }
      return Boolean(values.grossFamilyIncome && values.downPayment)
    }
    if (effectiveCapitalSource === 'FINANCING') {
      return Boolean(values.grossFamilyIncome && values.downPayment)
    }
    return false
  }, [effectiveCapitalSource, hasLetterShortfall, letterShortfall, values])

  const onSelectCapitalSource = (value) => {
    onChange('capitalSource', value)
    onChange('ocrFinancingValidated', false)
    onChange('ocrFinancingConsortium', '')
    onChange('ocrFinancingCreditAmount', '')
    onChange('preApprovedGapStrategy', '')
    if (value !== 'OWN_FUNDS') onChange('availableOwnFunds', '')
    if (value !== 'PRE_APPROVED_CREDIT') onChange('preApprovedCreditValue', '')
    if (value !== 'FINANCING') {
      onChange('grossFamilyIncome', '')
      onChange('downPayment', '')
    }
    onNext()
  }

  return (
    <div className="chat-shell">
      <div className="progress"><span style={{ width: `${progress}%` }} /></div>

      {step === 0 && (
        <Bubble bot>
          <p>Vamos entender seu perfil para te mostrar imoveis ideais.</p>
          <button type="button" onClick={onNext}>Comecar</button>
        </Bubble>
      )}

      {step === 1 && (
        <Bubble bot>
          <p>Primeiro, me conta seus dados basicos para agilizar seu atendimento.</p>
          <input placeholder="Seu nome" value={values.name || ''} onChange={e => onChange('name', e.target.value)} />
          <input
            placeholder="Telefone (11) 9 8765-4321"
            value={values.phone || ''}
            maxLength={16}
            onChange={e => onChange('phone', maskPhoneBR(e.target.value))}
          />
          <StepActions
            onPrev={onPrev}
            onNext={onNext}
            canNext={Boolean(values.name?.trim()) && hasExactDigits(values.phone, 11)}
          />
        </Bubble>
      )}

      {step === 2 && (
        <Bubble bot>
          <p>Perfeito! Agora sobre o imovel ideal:</p>
          <select
            value={values.propertyType || ''}
            onChange={(e) => onChange('propertyType', e.target.value)}
          >
            <option value="">Tipo de imovel</option>
            {propertyTypeOptions.map((option) => (
              <option key={option} value={option === 'Outro' ? 'OUTRO' : option}>
                {option}
              </option>
            ))}
          </select>
          {values.propertyType === 'OUTRO' && (
            <input
              placeholder="Descreva o tipo do imovel"
              value={values.propertyTypeOther || ''}
              onChange={e => onChange('propertyTypeOther', e.target.value)}
            />
          )}
          <input
            list="desired-location-options"
            placeholder="Local desejado (ex: Londrina, PR)"
            value={values.desiredLocation || ''}
            onChange={e => onChange('desiredLocation', e.target.value)}
          />
          <datalist id="desired-location-options">
            {locationSuggestions.map((option) => (
              <option key={option} value={option} />
            ))}
          </datalist>
          <small className="hint">Digite para receber sugestoes de Cidade, Estado.</small>
          <input
            placeholder="Valor pretendido"
            value={values.desiredPropertyValue || ''}
            onChange={e => onChange('desiredPropertyValue', formatCurrencyBRLInput(e.target.value))}
          />
          <StepActions onPrev={onPrev} onNext={onNext} canNext={canContinueStep2} />
        </Bubble>
      )}

      {step === 3 && (
        <Bubble bot>
          <p>Como voce planeja comprar o imovel?</p>
          {capitalOptions.map(op => (
            <button type="button" className="ghost" key={op.value} onClick={() => onSelectCapitalSource(op.value)}>
              {op.label}
            </button>
          ))}
          <StepActions onPrev={onPrev} onNext={onNext} canNext={Boolean(values.capitalSource)} nextLabel="Avancar" />
        </Bubble>
      )}

      {step === 4 && (
        <Bubble bot>
          <p>Otimo! Isso ajuda a encontrar imoveis ideais para seu momento.</p>
          {values.capitalSource === 'OWN_FUNDS' && (
            <input
              placeholder="Valor disponivel"
              value={values.availableOwnFunds || ''}
              onChange={e => onChange('availableOwnFunds', formatCurrencyBRLInput(e.target.value))}
            />
          )}
          {values.capitalSource === 'PRE_APPROVED_CREDIT' && (
            <>
              <input
                placeholder="Valor da carta de credito contemplada"
                value={values.preApprovedCreditValue || ''}
                onChange={e => {
                  onChange('preApprovedCreditValue', formatCurrencyBRLInput(e.target.value))
                  onChange('preApprovedGapStrategy', '')
                  onChange('availableOwnFunds', '')
                  onChange('grossFamilyIncome', '')
                  onChange('downPayment', '')
                }}
              />
              {hasLetterShortfall && (
                <div className="letter-gap-branch">
                  <p>
                    Falta <strong>{formatCurrencyBRLInput(String(Math.round(letterShortfall * 100)))}</strong> para chegar no valor do imovel.
                    O restante sera com recursos proprios ou financiamento?
                  </p>
                  <div className="role-picker">
                    <button
                      type="button"
                      className={values.preApprovedGapStrategy === 'OWN_FUNDS' ? 'active' : ''}
                      onClick={() => {
                        onChange('preApprovedGapStrategy', 'OWN_FUNDS')
                        onChange('grossFamilyIncome', '')
                        onChange('downPayment', '')
                      }}
                    >
                      Recursos proprios
                    </button>
                    <button
                      type="button"
                      className={values.preApprovedGapStrategy === 'FINANCING' ? 'active' : ''}
                      onClick={() => {
                        onChange('preApprovedGapStrategy', 'FINANCING')
                        onChange('availableOwnFunds', '')
                      }}
                    >
                      Financiamento
                    </button>
                  </div>
                  {values.preApprovedGapStrategy === 'OWN_FUNDS' && (
                    <>
                      <input
                        placeholder="Valor complementar com recursos proprios"
                        value={values.availableOwnFunds || ''}
                        onChange={e => onChange('availableOwnFunds', formatCurrencyBRLInput(e.target.value))}
                      />
                      {(parseCurrencyBRL(values.availableOwnFunds) || 0) < letterShortfall && (
                        <small className="error">O valor complementar precisa cobrir pelo menos {formatCurrencyBRLInput(String(Math.round(letterShortfall * 100)))}.</small>
                      )}
                    </>
                  )}
                  {values.preApprovedGapStrategy === 'FINANCING' && (
                    <>
                      <input
                        placeholder="Renda familiar bruta"
                        value={values.grossFamilyIncome || ''}
                        onChange={e => onChange('grossFamilyIncome', formatCurrencyBRLInput(e.target.value))}
                      />
                      <input
                        placeholder="Valor de entrada complementar"
                        value={values.downPayment || ''}
                        onChange={e => onChange('downPayment', formatCurrencyBRLInput(e.target.value))}
                      />
                    </>
                  )}
                </div>
              )}
            </>
          )}
          {values.capitalSource === 'FINANCING' && (
            <>
              <input
                placeholder="Renda familiar bruta"
                value={values.grossFamilyIncome || ''}
                onChange={e => onChange('grossFamilyIncome', formatCurrencyBRLInput(e.target.value))}
              />
              <input
                placeholder="Valor de entrada"
                value={values.downPayment || ''}
                onChange={e => onChange('downPayment', formatCurrencyBRLInput(e.target.value))}
              />
            </>
          )}
          <StepActions onPrev={onPrev} onNext={onNext} canNext={canContinueStep4} />
        </Bubble>
      )}

      {step === 5 && (
        <Bubble bot>
          <p>Se quiser, envie comprovantes para enriquecer a analise (opcional).</p>
          {financingFlow && (
            <div className="serasa-tip">
              <h4>Dica para print do Serasa Score</h4>
              <p>
                Abra o app do Serasa, entre na tela "Acompanhe sua pontuacao" e garanta que o numero completo
                do score (ex: 823/1000) esteja visivel antes do print.
              </p>
              <ul>
                <li>Use brilho alto e evite reflexo na tela.</li>
                <li>Corte barras extras para focar no score.</li>
                <li>Cada imobiliaria pode configurar seu corte de score LOW.</li>
              </ul>
            </div>
          )}
          {preApprovedFlow && (
            <label>
              Print da carta de credito contemplada (opcional)
              <input type="file" onChange={e => onUpload('FINANCING_PROOF', e.target.files?.[0])} />
            </label>
          )}
          {financingFlow && (
            <label>
              Score Serasa (opcional)
              <input type="file" onChange={e => onUpload('SERASA_SCREENSHOT', e.target.files?.[0])} />
            </label>
          )}
          <small className="hint">
            Sem anexos, seguimos com a qualificacao usando dados informados no formulario.
          </small>
          <StepActions onPrev={onPrev} onNext={onNext} canNext nextLabel="Finalizar analise" />
        </Bubble>
      )}

      {step === 6 && (
        <Bubble bot>
          <p>Um especialista da imobiliaria vai te atender com opcoes compativeis com seu perfil.</p>
          {loading && <small>Processando sua qualificacao...</small>}
          {!loading && <small>Qualificacao concluida. Obrigado!</small>}
        </Bubble>
      )}
    </div>
  )
}

function Bubble({ children, bot }) {
  return <div className={`bubble ${bot ? 'bot' : 'user'}`}>{children}</div>
}

function StepActions({ onPrev, onNext, canNext, nextLabel = 'Continuar' }) {
  return (
    <div className="step-actions">
      <button type="button" className="ghost" onClick={onPrev}>Voltar</button>
      <button type="button" onClick={onNext} disabled={!canNext}>{nextLabel}</button>
    </div>
  )
}

function resolveEffectiveCapitalSource(values) {
  const selected = values.capitalSource
  if (selected !== 'PRE_APPROVED_CREDIT') {
    return selected
  }

  const desiredValue = parseCurrencyBRL(values.desiredPropertyValue) || 0
  const letterValue = parseCurrencyBRL(values.preApprovedCreditValue) || 0
  const hasShortfall = desiredValue > 0 && letterValue > 0 && letterValue < desiredValue
  if (hasShortfall && values.preApprovedGapStrategy === 'FINANCING') {
    return 'PRE_APPROVED_CREDIT_PLUS_FINANCING'
  }

  return 'PRE_APPROVED_CREDIT'
}

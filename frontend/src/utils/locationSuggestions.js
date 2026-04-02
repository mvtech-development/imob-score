const LOCATION_OPTIONS = [
  'Sao Paulo, SP',
  'Campinas, SP',
  'Santos, SP',
  'Ribeirao Preto, SP',
  'Sao Jose dos Campos, SP',
  'Sorocaba, SP',
  'Sao Jose do Rio Preto, SP',
  'Bauru, SP',
  'Piracicaba, SP',
  'Jundiai, SP',
  'Sao Bernardo do Campo, SP',
  'Santo Andre, SP',
  'Osasco, SP',
  'Guarulhos, SP',
  'Barueri, SP',
  'Curitiba, PR',
  'Londrina, PR',
  'Maringa, PR',
  'Cascavel, PR',
  'Ponta Grossa, PR',
  'Foz do Iguacu, PR',
  'Florianopolis, SC',
  'Joinville, SC',
  'Blumenau, SC',
  'Itajai, SC',
  'Balneario Camboriu, SC',
  'Criciuma, SC',
  'Porto Alegre, RS',
  'Caxias do Sul, RS',
  'Novo Hamburgo, RS',
  'Pelotas, RS',
  'Santa Maria, RS',
  'Belo Horizonte, MG',
  'Uberlandia, MG',
  'Uberaba, MG',
  'Juiz de Fora, MG',
  'Contagem, MG',
  'Montes Claros, MG',
  'Goiania, GO',
  'Anapolis, GO',
  'Aparecida de Goiania, GO',
  'Brasilia, DF',
  'Rio de Janeiro, RJ',
  'Niteroi, RJ',
  'Petropolis, RJ',
  'Nova Iguacu, RJ',
  'Campos dos Goytacazes, RJ',
  'Vitoria, ES',
  'Vila Velha, ES',
  'Serra, ES',
  'Salvador, BA',
  'Feira de Santana, BA',
  'Vitoria da Conquista, BA',
  'Lauro de Freitas, BA',
  'Recife, PE',
  'Jaboatao dos Guararapes, PE',
  'Olinda, PE',
  'Caruaru, PE',
  'Fortaleza, CE',
  'Caucaia, CE',
  'Juazeiro do Norte, CE',
  'Sobral, CE',
  'Natal, RN',
  'Mossoro, RN',
  'Joao Pessoa, PB',
  'Campina Grande, PB',
  'Maceio, AL',
  'Aracaju, SE',
  'Teresina, PI',
  'Sao Luis, MA',
  'Belem, PA',
  'Ananindeua, PA',
  'Santarem, PA',
  'Manaus, AM',
  'Palmas, TO',
  'Cuiaba, MT',
  'Varzea Grande, MT',
  'Campo Grande, MS',
  'Dourados, MS',
  'Porto Velho, RO',
  'Rio Branco, AC',
  'Boa Vista, RR',
  'Macapa, AP'
]

function normalizeText(value) {
  return (value || '')
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
}

export function getLocationSuggestions(query, limit = 8) {
  if (!query || !query.trim()) {
    return LOCATION_OPTIONS.slice(0, limit)
  }

  const normalizedQuery = normalizeText(query)
  const startsWithMatches = []
  const includesMatches = []

  for (const option of LOCATION_OPTIONS) {
    const normalizedOption = normalizeText(option)
    if (normalizedOption.startsWith(normalizedQuery)) {
      startsWithMatches.push(option)
      continue
    }
    if (normalizedOption.includes(normalizedQuery)) {
      includesMatches.push(option)
    }
  }

  return [...startsWithMatches, ...includesMatches].slice(0, limit)
}

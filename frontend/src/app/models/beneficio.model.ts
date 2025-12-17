export interface Beneficio {
  id: number;
  nome: string;
  descricao: string;
  valor: number;
  ativo: boolean;
}

export interface TransferenciaRequest {
  origemId: number;
  destinoId: number;
  valor: number;
}

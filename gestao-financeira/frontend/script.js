const API_URL = "http://localhost:8080/api";

// ---------- Elementos ----------
const $ = (sel) => document.querySelector(sel);
const inputNome = $('#input-nome');
const inputValor = $('#valor-transacao');
const inputData = $('#input-data');
const selectTipo = $('#caixa-select');
const selectCategoria = $('#select-categoria');
const filtroMes = $('#filtro-mes');
const botaoSalvar = $('#botao-salvar');
const botaoCancelar = $('#botao-cancelar');
const erroForm = $('#erro-form');
const lista = $('#lista');
const elSaldo = $('.saldo-atual');
const elEntradas = $('.saldo-atual-entrada');
const elSaidas = $('.saldo-atual-saida');
const elInvestido = $('.saldo-atual-investido');

// ---------- Estado ----------
let transacoes = [];
let categorias = [];
let editandoId = null;
let graficoCategorias = null;
let graficoResumo = null;

// ---------- Utilidades ----------
const formatar = (valor) =>
  Number(valor).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });

const formatarData = (iso) => iso.split("-").reverse().join("/");

function escapar(texto) {
  const d = document.createElement("div");
  d.textContent = texto;
  return d.innerHTML;
}

function hojeISO() {
  const d = new Date();
  const p = (n) => String(n).padStart(2, "0");
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`;
}

function mostrarErro(msg) {
  erroForm.textContent = msg;
  erroForm.hidden = !msg;
}

// Chamada à API. Se o backend devolver erro, lança Error com a mensagem legível.
async function api(caminho, opcoes = {}) {
  let resposta;
  try {
    resposta = await fetch(API_URL + caminho, {
      headers: { "Content-Type": "application/json" },
      ...opcoes,
    });
  } catch {
    throw new Error("Não foi possível conectar ao servidor (http://localhost:8080).");
  }

  if (resposta.status === 204) return null;

  const corpo = await resposta.json().catch(() => null);
  if (!resposta.ok) {
    let msg = corpo?.mensagem || "Erro inesperado.";
    if (corpo?.campos) msg += " " + Object.values(corpo.campos).join(" | ");
    throw new Error(msg);
  }
  return corpo;
}

// ---------- Carregamento ----------
async function carregarCategorias() {
  categorias = await api("/categorias");
  selectCategoria.innerHTML = categorias
    .map((c) => `<option value="${c.id}">${escapar(c.nome)}</option>`)
    .join("");
}

async function carregarMes() {
  const mes = filtroMes.value;
  try {
    const [lst, resumo] = await Promise.all([
      api(`/transacoes?mes=${mes}`),
      api(`/resumo?mes=${mes}`),
    ]);
    transacoes = lst;
    renderizarLista();
    renderizarResumo(resumo);
  } catch (e) {
    alert(e.message);
  }
}

// ---------- Renderização ----------
function renderizarLista() {
  if (transacoes.length === 0) {
    lista.innerHTML = `<p class="vazio">Nenhuma transação neste mês.</p>`;
    return;
  }

  lista.innerHTML = transacoes
    .map((t) => {
      const entrada = t.tipo === "ENTRADA";
      return `
        <div class="item">
          <div class="info">
            <span class="nome">${escapar(t.nome)}</span>
            <span class="meta"><span class="badge">${escapar(t.categoriaNome)}</span>${formatarData(t.data)}</span>
          </div>
          <span class="${entrada ? "valor" : "valor-negativo"}">
            ${entrada ? "+" : "-"} ${formatar(t.valor)}
          </span>
          <span class="editar" data-id="${t.id}" title="Editar">✏️</span>
          <span class="excluir" data-id="${t.id}" title="Excluir">
            <img class="imagem-excluir" src="imagens/icons8-delete-30.png" alt="Excluir">
          </span>
        </div>`;
    })
    .join("");
}

function renderizarResumo(r) {
  elSaldo.textContent = formatar(r.saldo);
  elEntradas.textContent = formatar(r.totalEntradas);
  elSaidas.textContent = formatar(r.totalSaidas);
  elInvestido.textContent = formatar(r.totalInvestido);
  desenharGraficos(r);
}

const CORES = ["#4f7cff", "#ff6b6b", "#ffd166", "#06d6a0", "#b388ff", "#ff9f43", "#48dbfb", "#f368e0"];

function desenharGraficos(r) {
  Chart.defaults.color = "#ffffff";

  // 1) Rosca: saídas por categoria
  const vazio = r.saidasPorCategoria.length === 0;
  $('#vazio-categorias').hidden = !vazio;
  $('#grafico-categorias').parentElement.hidden = vazio;
  if (graficoCategorias) graficoCategorias.destroy();
  if (!vazio) {
    graficoCategorias = new Chart($('#grafico-categorias'), {
      type: "doughnut",
      data: {
        labels: r.saidasPorCategoria.map((c) => c.categoria),
        datasets: [{
          data: r.saidasPorCategoria.map((c) => Number(c.total)),
          backgroundColor: CORES,
          borderColor: "rgb(34, 34, 59)",
        }],
      },
      options: {
        maintainAspectRatio: false,
        plugins: {
          tooltip: { callbacks: { label: (ctx) => ` ${ctx.label}: ${formatar(ctx.parsed)}` } },
        },
      },
    });
  }

  // 2) Barras: entradas x gastos x investimentos
  const gastos = Number(r.totalSaidas) - Number(r.totalInvestido);
  if (graficoResumo) graficoResumo.destroy();
  graficoResumo = new Chart($('#grafico-resumo'), {
    type: "bar",
    data: {
      labels: ["Entradas", "Gastos", "Investimentos"],
      datasets: [{
        data: [Number(r.totalEntradas), gastos, Number(r.totalInvestido)],
        backgroundColor: ["#06d6a0", "#ff6b6b", "#4f7cff"],
      }],
    },
    options: {
      maintainAspectRatio: false,
      plugins: {
        legend: { display: false },
        tooltip: { callbacks: { label: (ctx) => " " + formatar(ctx.parsed.y) } },
      },
      scales: {
        x: { ticks: { color: "#fff" }, grid: { display: false } },
        y: { beginAtZero: true, ticks: { color: "#fff" }, grid: { color: "rgba(255,255,255,0.1)" } },
      },
    },
  });
}

// ---------- Formulário ----------
function limparFormulario() {
  editandoId = null;
  inputNome.value = "";
  inputValor.value = "";
  inputData.value = hojeISO();
  selectTipo.value = "ENTRADA";
  botaoSalvar.textContent = "+ Adicionar";
  botaoCancelar.hidden = true;
  mostrarErro("");
}

async function salvar() {
  mostrarErro("");
  const valor = parseFloat(inputValor.value.replace(",", "."));

  const corpo = {
    nome: inputNome.value.trim(),
    valor: isNaN(valor) ? null : valor,
    tipo: selectTipo.value,
    data: inputData.value || null,
    categoriaId: Number(selectCategoria.value) || null,
  };

  try {
    if (editandoId) {
      await api(`/transacoes/${editandoId}`, { method: "PUT", body: JSON.stringify(corpo) });
    } else {
      await api("/transacoes", { method: "POST", body: JSON.stringify(corpo) });
    }
    // Se a data cair em outro mês, mostra esse mês para o usuário ver o resultado
    filtroMes.value = corpo.data.slice(0, 7);
    limparFormulario();
    await carregarMes();
  } catch (e) {
    mostrarErro(e.message);
  }
}

function iniciarEdicao(id) {
  const t = transacoes.find((x) => String(x.id) === String(id));
  if (!t) return;
  editandoId = t.id;
  inputNome.value = t.nome;
  inputValor.value = String(t.valor).replace(".", ",");
  inputData.value = t.data;
  selectTipo.value = t.tipo;
  selectCategoria.value = String(t.categoriaId);
  botaoSalvar.textContent = "💾 Salvar";
  botaoCancelar.hidden = false;
  mostrarErro("");
  inputNome.focus();
  window.scrollTo({ top: document.body.scrollHeight, behavior: "smooth" });
}

async function excluir(id) {
  if (!confirm("Excluir esta transação?")) return;
  try {
    await api(`/transacoes/${id}`, { method: "DELETE" });
    if (String(editandoId) === String(id)) limparFormulario();
    await carregarMes();
  } catch (e) {
    alert(e.message);
  }
}

// ---------- Eventos ----------
lista.addEventListener("click", (e) => {
  const ed = e.target.closest(".editar");
  const ex = e.target.closest(".excluir");
  if (ed) iniciarEdicao(ed.dataset.id);
  else if (ex) excluir(ex.dataset.id);
});

botaoSalvar.addEventListener("click", salvar);
botaoCancelar.addEventListener("click", limparFormulario);
filtroMes.addEventListener("change", () => filtroMes.value && carregarMes());

// ---------- Início ----------
(async function iniciar() {
  filtroMes.value = hojeISO().slice(0, 7);
  inputData.value = hojeISO();
  try {
    await carregarCategorias();
    await carregarMes();
  } catch (e) {
    alert(e.message);
  }
})();

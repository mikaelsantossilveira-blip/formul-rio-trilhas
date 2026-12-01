const form = document.getElementById("cadastro-form");
const telefoneInput = document.getElementById("telefone");
const emailInput = document.getElementById("email");
const cpfInput = document.getElementById("cpf");
const dataNascimentoInput = document.getElementById("data-nascimento");
const termosInput = document.getElementById("termos");
const btnCancelar = document.getElementById("btn-cancelar");
const formFeedback = document.getElementById("form-feedback");

const erroElements = {
  telefone: document.getElementById("erro-telefone"),
  email: document.getElementById("erro-email"),
  cpf: document.getElementById("erro-cpf"),
  dataNascimento: document.getElementById("erro-data-nascimento"),
  termos: document.getElementById("erro-termos"),
};

function apenasDigitos(valor) {
  return valor.replace(/\D/g, "");
}

function formatarDataInput(valor) {
  const digitos = apenasDigitos(valor).slice(0, 8);
  if (digitos.length <= 2) return digitos;
  if (digitos.length <= 4) return `${digitos.slice(0, 2)}/${digitos.slice(2)}`;
  return `${digitos.slice(0, 2)}/${digitos.slice(2, 4)}/${digitos.slice(4)}`;
}

function formatarCPFInput(valor) {
  const digitos = apenasDigitos(valor).slice(0, 11);
  if (digitos.length <= 3) return digitos;
  if (digitos.length <= 6) return `${digitos.slice(0, 3)}.${digitos.slice(3)}`;
  if (digitos.length <= 9) {
    return `${digitos.slice(0, 3)}.${digitos.slice(3, 6)}.${digitos.slice(6)}`;
  }
  return `${digitos.slice(0, 3)}.${digitos.slice(3, 6)}.${digitos.slice(6, 9)}-${digitos.slice(9)}`;
}

function formatarTelefoneInput(valor) {
  const digitos = apenasDigitos(valor).slice(0, 11);
  if (digitos.length === 0) return "";
  if (digitos.length <= 2) return `(${digitos}`;
  if (digitos.length <= 6) return `(${digitos.slice(0, 2)}) ${digitos.slice(2)}`;
  if (digitos.length <= 10) {
    return `(${digitos.slice(0, 2)}) ${digitos.slice(2, 6)}-${digitos.slice(6)}`;
  }
  return `(${digitos.slice(0, 2)}) ${digitos.slice(2, 7)}-${digitos.slice(7)}`;
}

function setFieldError(input, errorEl, message) {
  if (message) {
    input.classList.add("is-invalid");
    errorEl.textContent = message;
    return false;
  }
  input.classList.remove("is-invalid");
  errorEl.textContent = "";
  return true;
}

// 1. Telefone: DDD + número (10 ou 11 números), sem letras
function validarTelefone(valor) {
  const limpo = valor.trim();
  if (!limpo) {
    return "Insira um número de telefone válido";
  }
  if (/[a-zA-Z]/.test(limpo)) {
    return "Insira um número de telefone válido (sem letras)";
  }
  const digitos = apenasDigitos(limpo);
  if (digitos.length !== 10 && digitos.length !== 11) {
    return "Insira um número de telefone válido (DDD + 10 ou 11 dígitos)";
  }
  return "";
}

// 2. E-mail: formato com @ e domínio
function validarEmail(valor) {
  const email = valor.trim();
  const regexEmail = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;
  if (!email || !regexEmail.test(email)) {
    return "Insira um e-mail válido";
  }
  return "";
}

// 3. CPF: 11 números e cálculo dos dígitos verificadores
function validarCPF(valor) {
  const digitos = apenasDigitos(valor);

  if (digitos.length !== 11) {
    return "Insira um CPF válido com 11 números";
  }

  if (/^(\d)\1{10}$/.test(digitos)) {
    return "Insira um CPF válido";
  }

  let soma = 0;
  for (let i = 0; i < 9; i++) {
    soma += Number(digitos[i]) * (10 - i);
  }
  let resto = (soma * 10) % 11;
  if (resto === 10 || resto === 11) resto = 0;
  if (resto !== Number(digitos[9])) {
    return "Insira um CPF válido";
  }

  soma = 0;
  for (let i = 0; i < 10; i++) {
    soma += Number(digitos[i]) * (11 - i);
  }
  resto = (soma * 10) % 11;
  if (resto === 10 || resto === 11) resto = 0;
  if (resto !== Number(digitos[10])) {
    return "Insira um CPF válido";
  }

  return "";
}

// 4. Data de nascimento: aceita DD/MM/AAAA ou AAAA-MM-DD, valida calendário real e não futura
function validarDataNascimento(valor) {
  const texto = valor.trim();
  if (!texto) {
    return "Insira uma data de nascimento válida";
  }

  let dia;
  let mes;
  let ano;

  const matchBR = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec(texto);
  const matchISO = /^(\d{4})-(\d{2})-(\d{2})$/.exec(texto);

  if (matchBR) {
    dia = Number(matchBR[1]);
    mes = Number(matchBR[2]);
    ano = Number(matchBR[3]);
  } else if (matchISO) {
    ano = Number(matchISO[1]);
    mes = Number(matchISO[2]);
    dia = Number(matchISO[3]);
  } else {
    return "Insira uma data de nascimento válida (DD/MM/AAAA)";
  }

  const dataInformada = new Date(ano, mes - 1, dia);
  const existeNoCalendario =
    dataInformada.getFullYear() === ano &&
    dataInformada.getMonth() === mes - 1 &&
    dataInformada.getDate() === dia;

  if (!existeNoCalendario || ano < 1900) {
    return "Insira uma data de nascimento que exista";
  }

  const hoje = new Date();
  const hojeSemHora = new Date(hoje.getFullYear(), hoje.getMonth(), hoje.getDate());

  if (dataInformada > hojeSemHora) {
    return "A data de nascimento não pode ser no futuro";
  }

  return "";
}

function validarTermos(marcado) {
  if (!marcado) {
    return "É necessário aceitar os Termos e Condições e a Política de Privacidade";
  }
  return "";
}

function validarCampo(nomeCampo) {
  switch (nomeCampo) {
    case "telefone":
      return setFieldError(
        telefoneInput,
        erroElements.telefone,
        validarTelefone(telefoneInput.value)
      );
    case "email":
      return setFieldError(
        emailInput,
        erroElements.email,
        validarEmail(emailInput.value)
      );
    case "cpf":
      return setFieldError(
        cpfInput,
        erroElements.cpf,
        validarCPF(cpfInput.value)
      );
    case "dataNascimento":
      return setFieldError(
        dataNascimentoInput,
        erroElements.dataNascimento,
        validarDataNascimento(dataNascimentoInput.value)
      );
    case "termos":
      return setFieldError(
        termosInput,
        erroElements.termos,
        validarTermos(termosInput.checked)
      );
    default:
      return true;
  }
}

dataNascimentoInput.addEventListener("input", () => {
  dataNascimentoInput.value = formatarDataInput(dataNascimentoInput.value);
  if (dataNascimentoInput.classList.contains("is-invalid")) {
    validarCampo("dataNascimento");
  }
});

cpfInput.addEventListener("input", () => {
  cpfInput.value = formatarCPFInput(cpfInput.value);
  if (cpfInput.classList.contains("is-invalid")) {
    validarCampo("cpf");
  }
});

telefoneInput.addEventListener("input", () => {
  if (!/[a-zA-Z]/.test(telefoneInput.value)) {
    telefoneInput.value = formatarTelefoneInput(telefoneInput.value);
  }
  if (telefoneInput.classList.contains("is-invalid")) {
    validarCampo("telefone");
  }
});

emailInput.addEventListener("input", () => {
  if (emailInput.classList.contains("is-invalid")) {
    validarCampo("email");
  }
});

dataNascimentoInput.addEventListener("blur", () => validarCampo("dataNascimento"));
cpfInput.addEventListener("blur", () => validarCampo("cpf"));
emailInput.addEventListener("blur", () => validarCampo("email"));
telefoneInput.addEventListener("blur", () => validarCampo("telefone"));
termosInput.addEventListener("change", () => validarCampo("termos"));

form.addEventListener("submit", (event) => {
  event.preventDefault();

  const dataValida = validarCampo("dataNascimento");
  const cpfValido = validarCampo("cpf");
  const emailValido = validarCampo("email");
  const telefoneValido = validarCampo("telefone");
  const termosValidos = validarCampo("termos");

  if (!dataValida || !cpfValido || !emailValido || !telefoneValido || !termosValidos) {
    formFeedback.textContent =
      "Verifique os campos destacados antes de concluir a inscrição.";
    formFeedback.className = "form-feedback error";
    return;
  }

  formFeedback.textContent = "Dados conferidos com sucesso!";
  formFeedback.className = "form-feedback success";
});

btnCancelar.addEventListener("click", () => {
  form.reset();
  formFeedback.textContent = "";
  formFeedback.className = "form-feedback";

  setFieldError(telefoneInput, erroElements.telefone, "");
  setFieldError(emailInput, erroElements.email, "");
  setFieldError(cpfInput, erroElements.cpf, "");
  setFieldError(dataNascimentoInput, erroElements.dataNascimento, "");
  setFieldError(termosInput, erroElements.termos, "");
});

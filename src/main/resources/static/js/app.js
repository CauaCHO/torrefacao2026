const endpoints = {
    health: "/api/health",
    profiles: "/api/perfis-torra",
    producers: "/api/produtores-cafe",
    lots: "/api/lotes-cafe"
};

const state = { profiles: [], producers: [], lots: [] };
let toastTimer;
let acesso;

const currency = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });
const decimal = new Intl.NumberFormat("pt-BR", { minimumFractionDigits: 2, maximumFractionDigits: 3 });
const localDate = new Intl.DateTimeFormat("pt-BR", { timeZone: "UTC" });

async function request(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: {
            ...(options.body && { "Content-Type": "application/json; charset=utf-8" }),
            ...(acesso && url !== "/api/auth/login" && { Authorization: "Bearer " + acesso }),
            ...options.headers
        }
    });

    const contentType = response.headers.get("content-type") || "";
    let body;
    if (contentType.includes("application/json")) {
        const rawBody = await response.text();
        try {
            body = rawBody ? JSON.parse(rawBody) : null;
        } catch {
            body = rawBody;
        }
    } else {
        body = await response.text();
    }

    if (!response.ok) {
        const fieldMessages = body?.fields ? Object.values(body.fields).join(" • ") : "";
        if (response.status === 401) {
            acesso = undefined;
            throw new Error("Entre com um login e uma senha válidos.");
        }
        throw new Error(fieldMessages || body?.message || `A operação retornou ${response.status}`);
    }

    return body;
}

function showToast(message, isError = false) {
    const toast = document.querySelector("#toast");
    clearTimeout(toastTimer);
    toast.textContent = message;
    toast.classList.toggle("error", isError);
    toast.classList.add("visible");
    toastTimer = setTimeout(() => toast.classList.remove("visible"), 4200);
}

function setBusy(button, busy, busyText) {
    if (!button.dataset.originalText) button.dataset.originalText = button.textContent;
    button.disabled = busy;
    button.textContent = busy ? busyText : button.dataset.originalText;
}

async function checkHealth() {
    const status = document.querySelector("#apiStatus");
    const label = document.querySelector("#apiStatusText");
    const card = document.querySelector("#apiHealthCard");
    const title = document.querySelector("#apiHealthTitle");
    const description = document.querySelector("#apiHealthDescription");
    try {
        const result = await request(endpoints.health);
        status.className = "api-status online";
        label.textContent = result === "OK" ? "API online" : "API respondendo";
        card.classList.remove("offline");
        title.textContent = "API operacional";
        description.innerHTML = "O endpoint <code>GET /api/health</code> confirma que o servidor está respondendo.";
    } catch {
        status.className = "api-status offline";
        label.textContent = "API indisponível";
        card.classList.add("offline");
        title.textContent = "API indisponível";
        description.innerHTML = "Não foi possível consultar <code>GET /api/health</code>. Confirme se a aplicação está em execução.";
    }
}

async function loadData(showSuccess = false) {
    try {
        const [profiles, producers, lots] = await Promise.all([
            request(endpoints.profiles),
            request(endpoints.producers),
            request(endpoints.lots)
        ]);
        state.profiles = profiles;
        state.producers = producers;
        state.lots = lots;
        render();
        if (showSuccess) showToast("Dados atualizados.");
    } catch (error) {
        showToast(`Não foi possível consultar a API: ${error.message}`, true);
        renderLotsError();
    }
}

function render() {
    renderMetrics();
    renderSelects();
    renderLots();
    renderEntityLists();
}

function renderMetrics() {
    const totalWeight = state.lots.reduce((total, lot) => total + Number(lot.pesoDisponivel || 0), 0);
    const totalValue = state.lots.reduce((total, lot) => total + Number(lot.valorDisponivel || 0), 0);
    document.querySelector("#profileCount").textContent = state.profiles.length;
    document.querySelector("#producerCount").textContent = state.producers.length;
    document.querySelector("#heroLotCount").textContent = state.lots.length;
    document.querySelector("#availableWeight").textContent = `${decimal.format(totalWeight)} kg`;
    document.querySelector("#inventoryValue").textContent = currency.format(totalValue);
}

function renderSelects() {
    const profileSelect = document.querySelector("#lotProfile");
    const selectedProfile = profileSelect.value;
    profileSelect.innerHTML = state.profiles.length
        ? `<option value="">Selecione o perfil</option>${state.profiles.map(profile =>
            `<option value="${profile.id}">${escapeHtml(profile.nome)}</option>`).join("")}`
        : `<option value="">Cadastre um perfil primeiro</option>`;
    if (state.profiles.some(profile => String(profile.id) === selectedProfile)) profileSelect.value = selectedProfile;

    const producerSelect = document.querySelector("#lotProducer");
    const selectedProducer = producerSelect.value;
    producerSelect.innerHTML = `<option value="">Sem produtor informado</option>${state.producers.map(producer =>
        `<option value="${producer.id}">${escapeHtml(producer.nome)}</option>`).join("")}`;
    if (state.producers.some(producer => String(producer.id) === selectedProducer)) producerSelect.value = selectedProducer;
}

function renderLots() {
    const body = document.querySelector("#lotsTableBody");
    if (!state.lots.length) {
        body.innerHTML = `<tr><td colspan="10" class="empty-state">Nenhum lote cadastrado. Use o formulário ou carregue os exemplos.</td></tr>`;
        return;
    }

    body.innerHTML = state.lots.map(lot => `
        <tr>
            <td><strong>${escapeHtml(lot.codigoLote)}</strong></td>
            <td>${escapeHtml(lot.descricao)}</td>
            <td>${escapeHtml(lot.perfilTorraNome)}</td>
            <td>${escapeHtml(lot.produtorCafeNome || "Não informado")}</td>
            <td>${formatDate(lot.dataTorra)}</td>
            <td>${decimal.format(Number(lot.pesoDisponivel))} kg</td>
            <td>${decimal.format(Number(lot.pesoMinimo))} kg</td>
            <td>${currency.format(Number(lot.precoPorQuilograma))}</td>
            <td>${currency.format(Number(lot.valorDisponivel))}</td>
            <td><span class="status-badge ${lot.status === "INATIVO" ? "inactive" : ""}">${escapeHtml(lot.status)}</span></td>
        </tr>`).join("");
}

function renderLotsError() {
    document.querySelector("#lotsTableBody").innerHTML =
        `<tr><td colspan="10" class="empty-state">Não foi possível carregar os lotes. Confirme se a aplicação está em execução.</td></tr>`;
}

function formatDate(value) {
    if (!value) return "—";
    const date = new Date(`${value}T00:00:00Z`);
    return Number.isNaN(date.getTime()) ? escapeHtml(value) : localDate.format(date);
}

function renderEntityLists() {
    document.querySelector("#profilesList").innerHTML = state.profiles.length
        ? state.profiles.map(profile => `<li><span>${escapeHtml(profile.nome)}</span><small>${escapeHtml(profile.status)}</small></li>`).join("")
        : "<li>Nenhum perfil cadastrado</li>";

    document.querySelector("#producersList").innerHTML = state.producers.length
        ? state.producers.map(producer => `<li><span>${escapeHtml(producer.nome)}</span><small>${escapeHtml(producer.status)}</small></li>`).join("")
        : "<li>Nenhum produtor cadastrado</li>";
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

document.querySelector("#profileForm").addEventListener("submit", async event => {
    event.preventDefault();
    const button = event.currentTarget.querySelector("button");
    setBusy(button, true, "Salvando...");
    try {
        await request(endpoints.profiles, {
            method: "POST",
            body: JSON.stringify({ nome: document.querySelector("#profileName").value.trim() })
        });
        event.currentTarget.reset();
        await loadData();
        showToast("Perfil de torra cadastrado com sucesso.");
    } catch (error) {
        showToast(error.message, true);
    } finally {
        setBusy(button, false);
    }
});

document.querySelector("#producerForm").addEventListener("submit", async event => {
    event.preventDefault();
    const button = event.currentTarget.querySelector("button");
    setBusy(button, true, "Salvando...");
    try {
        await request(endpoints.producers, {
            method: "POST",
            body: JSON.stringify({
                nome: document.querySelector("#producerName").value.trim(),
                cnpj: document.querySelector("#producerCnpj").value.replace(/\D/g, "")
            })
        });
        event.currentTarget.reset();
        await loadData();
        showToast("Produtor cadastrado com sucesso.");
    } catch (error) {
        showToast(error.message, true);
    } finally {
        setBusy(button, false);
    }
});

document.querySelector("#producerCnpj").addEventListener("input", event => {
    const digits = event.target.value.replace(/\D/g, "").slice(0, 14);
    event.target.value = digits
        .replace(/^(\d{2})(\d)/, "$1.$2")
        .replace(/^(\d{2})\.(\d{3})(\d)/, "$1.$2.$3")
        .replace(/\.(\d{3})(\d)/, ".$1/$2")
        .replace(/(\d{4})(\d)/, "$1-$2");
});

document.querySelector("#lotForm").addEventListener("submit", async event => {
    event.preventDefault();
    const button = event.currentTarget.querySelector("button");
    const producerId = document.querySelector("#lotProducer").value;
    setBusy(button, true, "Cadastrando...");
    try {
        await request(endpoints.lots, {
            method: "POST",
            body: JSON.stringify({
                codigoLote: document.querySelector("#lotCode").value.trim(),
                descricao: document.querySelector("#lotDescription").value.trim(),
                pesoDisponivel: Number(document.querySelector("#lotWeight").value),
                precoPorQuilograma: Number(document.querySelector("#lotPrice").value),
                pesoMinimo: Number(document.querySelector("#lotMinimum").value),
                perfilTorraId: Number(document.querySelector("#lotProfile").value),
                produtorCafeId: producerId ? Number(producerId) : null
            })
        });
        event.currentTarget.reset();
        await loadData();
        showToast("Lote de café cadastrado com sucesso.");
    } catch (error) {
        showToast(error.message, true);
    } finally {
        setBusy(button, false);
    }
});

document.querySelector("#refreshButton").addEventListener("click", () => loadData(true));

document.querySelector("#loadDemoButton").addEventListener("click", async event => {
    const button = event.currentTarget;
    setBusy(button, true, "Carregando...");
    try {
        await loadData();
        const demoProfiles = ["Torra Clara", "Torra Média", "Torra Escura"];
        for (const nome of demoProfiles) {
            if (!state.profiles.some(profile => profile.nome.toLocaleLowerCase("pt-BR") === nome.toLocaleLowerCase("pt-BR"))) {
                await request(endpoints.profiles, { method: "POST", body: JSON.stringify({ nome }) });
            }
        }

        const demoProducers = [
            { nome: "Fazenda Serra Azul", cnpj: "12345678000190" },
            { nome: "Sítio Caparaó", cnpj: "98765432000110" }
        ];
        for (const producer of demoProducers) {
            if (!state.producers.some(item => item.cnpj === producer.cnpj)) {
                await request(endpoints.producers, { method: "POST", body: JSON.stringify(producer) });
            }
        }

        await loadData();
        const profileId = name => state.profiles.find(profile => profile.nome === name)?.id;
        const producerId = cnpj => state.producers.find(producer => producer.cnpj === cnpj)?.id;
        const demoLots = [
            {
                codigoLote: "LCF-2026-001", descricao: "Mantiqueira Doce — chocolate e caramelo",
                pesoDisponivel: 18.5, precoPorQuilograma: 62.9, pesoMinimo: 3,
                perfilTorraId: profileId("Torra Média"), produtorCafeId: producerId("12345678000190")
            },
            {
                codigoLote: "LCF-2026-002", descricao: "Cerrado Cacau — cacau e castanhas",
                pesoDisponivel: 12, precoPorQuilograma: 58.5, pesoMinimo: 2.5,
                perfilTorraId: profileId("Torra Escura"), produtorCafeId: producerId("12345678000190")
            },
            {
                codigoLote: "LCF-2026-003", descricao: "Caparaó Floral — jasmim e frutas amarelas",
                pesoDisponivel: 8.75, precoPorQuilograma: 71.9, pesoMinimo: 2,
                perfilTorraId: profileId("Torra Clara"), produtorCafeId: producerId("98765432000110")
            }
        ];
        for (const lot of demoLots) {
            if (!state.lots.some(item => item.codigoLote === lot.codigoLote)) {
                await request(endpoints.lots, { method: "POST", body: JSON.stringify(lot) });
            }
        }

        await loadData();
        showToast("Exemplos carregados. O sistema está pronto para a demonstração.");
        document.querySelector("#lotes").scrollIntoView({ behavior: "smooth" });
    } catch (error) {
        showToast(`Não foi possível carregar os exemplos: ${error.message}`, true);
    } finally {
        setBusy(button, false);
    }
});

checkHealth();
document.querySelector("#loginForm").addEventListener("submit", async event => {
    event.preventDefault();
    const formulario = event.currentTarget;
    try {
        const dados = Object.fromEntries(new FormData(formulario));
        const tokens = await request("/api/auth/login", { method: "POST", body: JSON.stringify(dados) });
        acesso = tokens.accessToken;
        formulario.reset();
        await loadData();
    } catch (error) {
        showToast(error.message, true);
    }
});
setInterval(checkHealth, 30000);

const API_BASE = 'http://localhost:8080/api';
let token = localStorage.getItem('token');
let currentUser = null;

// Autenticação
async function login() {
    const username = document.getElementById('login-username').value;
    const password = document.getElementById('login-password').value;

    try {
        const response = await fetch(`${API_BASE}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ login: username, senha: password })
        });

        if (response.ok) {
            const data = await response.json();
            token = data.token;
            localStorage.setItem('token', token);
            currentUser = data;
            updateAuthUI();
            loadPontos();
        } else {
            alert('Credenciais inválidas');
        }
    } catch (error) {
        console.error('Erro ao fazer login:', error);
        alert('Erro ao fazer login');
    }
}

async function register() {
    const login = document.getElementById('login').value;
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;

    try {
        const response = await fetch(`${API_BASE}/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ login, email, senha: password})
        });

        if (response.ok) {
            alert('Usuário registrado com sucesso! Faça login.');
            closeRegister();
        } else {
            const error = await response.text();
            alert(error);
        }
    } catch (error) {
        console.error('Erro ao registrar:', error);
        alert('Erro ao registrar usuário');
    }
}

function logout() {
    token = null;
    localStorage.removeItem('token');
    currentUser = null;
    updateAuthUI();
    loadPontos();
}

function updateAuthUI() {
    const loginSection = document.getElementById('login-section');
    const userSection = document.getElementById('user-section');
    const btnAddPonto = document.getElementById('btn-add-ponto');

    if (token) {
        loginSection.style.display = 'none';
        userSection.style.display = 'block';
        document.getElementById('user-name').textContent = currentUser?.login || 'Usuário';
        btnAddPonto.style.display = 'block';
    } else {
        loginSection.style.display = 'block';
        userSection.style.display = 'none';
        btnAddPonto.style.display = 'none';
    }
}

function showRegister() {
    document.getElementById('register-modal').style.display = 'block';
}

function closeRegister() {
    document.getElementById('register-modal').style.display = 'none';
}

// Pontos Turísticos
async function loadPontos() {
    const cidade = document.getElementById('filter-cidade').value;
    const nota = document.getElementById('filter-nota').value;
    
    let url = `${API_BASE}/pontos/public?page=0&size=20`;
    if (cidade) url += `&cidade=${encodeURIComponent(cidade)}`;
    if (nota) url += `&notaMinima=${nota}`;

    try {
        const response = await fetch(url);
        const data = await response.json();
        displayPontos(data.content);
    } catch (error) {
        console.error('Erro ao carregar pontos:', error);
    }
}

function displayPontos(pontos) {
    const container = document.getElementById('pontos-list');
    container.innerHTML = '';

    pontos.forEach(ponto => {
        const card = document.createElement('div');
        card.className = 'ponto-card';
        card.onclick = () => showPontoDetail(ponto.id);
        
        card.innerHTML = `
            <h3>${ponto.nome}</h3>
            <div class="cidade">📍 ${ponto.cidade}${ponto.estado ? ', ' + ponto.estado : ''}</div>
            ${ponto.notaMedia ? `<div class="nota">⭐ ${ponto.notaMedia.toFixed(1)}</div>` : ''}
            <div class="descricao">${ponto.descricao}</div>
        `;
        
        container.appendChild(card);
    });
}

async function showPontoDetail(pontoId) {
    try {
        const response = await fetch(`${API_BASE}/pontos/${pontoId}`, {
            headers: token ? { 'Authorization': `Bearer ${token}` } : {}
        });
        const ponto = await response.json();
        
        // Carregar dados adicionais
        const [avaliacoes, comentarios, fotos, hospedagens] = await Promise.all([
            fetch(`${API_BASE}/avaliacoes/ponto/${pontoId}`, {
                headers: token ? { 'Authorization': `Bearer ${token}` } : {}
            }).then(r => r.ok ? r.json() : []),
            fetch(`${API_BASE}/comentarios/ponto/${pontoId}?page=0&size=10`, {
                headers: token ? { 'Authorization': `Bearer ${token}` } : {}
            }).then(r => r.ok ? r.json().then(d => d.content || []) : []),
            fetch(`${API_BASE}/fotos/ponto/${pontoId}`, {
                headers: token ? { 'Authorization': `Bearer ${token}` } : {}
            }).then(r => r.ok ? r.json() : []),
            fetch(`${API_BASE}/hospedagens/ponto/${pontoId}`, {
                headers: token ? { 'Authorization': `Bearer ${token}` } : {}
            }).then(r => r.ok ? r.json() : [])
        ]);

        const content = document.getElementById('ponto-detail-content');
        content.innerHTML = `
            <h2>${ponto.nome}</h2>
            <p><strong>Cidade:</strong> ${ponto.cidade}${ponto.estado ? ', ' + ponto.estado : ''}${ponto.pais ? ', ' + ponto.pais : ''}</p>
            ${ponto.endereco ? `<p><strong>Endereço:</strong> ${ponto.endereco}</p>` : ''}
            ${ponto.notaMedia ? `<p><strong>Nota Média:</strong> ⭐ ${ponto.notaMedia.toFixed(1)}</p>` : ''}
            <p>${ponto.descricao}</p>
            
            ${ponto.latitude && ponto.longitude ? `
                <p><a href="https://www.google.com/maps?q=${ponto.latitude},${ponto.longitude}" target="_blank">📍 Ver no Google Maps</a></p>
            ` : ''}
            
            ${fotos.length > 0 ? `
                <div class="fotos-section">
                    ${fotos.map(foto => `<img src="${API_BASE.replace('/api', '')}${foto.url}" class="foto-item" alt="${foto.titulo || ''}">`).join('')}
                </div>
            ` : ''}
            
            ${token ? `
                <div class="avaliacao-section">
                    <h3>Avaliar</h3>
                    <input type="number" id="avaliacao-nota" min="1" max="5" placeholder="Nota (1-5)" value="5">
                    <textarea id="avaliacao-comentario" placeholder="Comentário (opcional)"></textarea>
                    <button onclick="salvarAvaliacao(${ponto.id})">Salvar Avaliação</button>
                </div>
                
                <div class="avaliacao-section">
                    <h3>Comentar</h3>
                    <textarea id="comentario-texto" placeholder="Seu comentário (máx. 500 caracteres)"></textarea>
                    <button onclick="salvarComentario(${ponto.id})">Salvar Comentário</button>
                </div>
            ` : ''}
            
            ${avaliacoes.length > 0 ? `
                <div class="avaliacao-section">
                    <h3>Avaliações (${avaliacoes.length})</h3>
                    ${avaliacoes.map(a => `
                        <div class="comentario">
                            <div class="usuario">${a.usuarioLogin || 'Usuário'} - ⭐ ${a.nota}</div>
                            ${a.comentario ? `<div>${a.comentario}</div>` : ''}
                        </div>
                    `).join('')}
                </div>
            ` : ''}
            
            ${comentarios.length > 0 ? `
                <div class="comentarios-section">
                    <h3>Comentários (${comentarios.length})</h3>
                    ${comentarios.map(c => `
                        <div class="comentario">
                            <div class="usuario">${c.usuarioLogin || 'Usuário'}</div>
                            <div class="data">${new Date(c.createdAt).toLocaleString('pt-BR')}</div>
                            <div>${c.texto}</div>
                        </div>
                    `).join('')}
                </div>
            ` : ''}
            
            ${hospedagens.length > 0 ? `
                <div class="hospedagens-section">
                    <h3>Hospedagens</h3>
                    ${hospedagens.map(h => `
                        <div class="hospedagem-item">
                            <h4>${h.nome}</h4>
                            ${h.endereco ? `<p>📍 ${h.endereco}</p>` : ''}
                            ${h.telefone ? `<p>📞 ${h.telefone}</p>` : ''}
                            ${h.precoMedio ? `<p>💰 R$ ${h.precoMedio.toFixed(2)}</p>` : ''}
                            ${h.linkReserva ? `<p><a href="${h.linkReserva}" target="_blank">Reservar</a></p>` : ''}
                        </div>
                    `).join('')}
                </div>
            ` : ''}
        `;
        
        document.getElementById('ponto-detail-modal').style.display = 'block';
    } catch (error) {
        console.error('Erro ao carregar detalhes:', error);
        alert('Erro ao carregar detalhes do ponto');
    }
}

function closePontoDetail() {
    document.getElementById('ponto-detail-modal').style.display = 'none';
}

async function salvarAvaliacao(pontoId) {
    const nota = parseInt(document.getElementById('avaliacao-nota').value);
    const comentario = document.getElementById('avaliacao-comentario').value;

    try {
        const response = await fetch(`${API_BASE}/avaliacoes`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({ pontoId, nota, comentario })
        });

        if (response.ok) {
            alert('Avaliação salva com sucesso!');
            showPontoDetail(pontoId);
        } else {
            const error = await response.text();
            alert(error);
        }
    } catch (error) {
        console.error('Erro ao salvar avaliação:', error);
        alert('Erro ao salvar avaliação');
    }
}

async function salvarComentario(pontoId) {
    const texto = document.getElementById('comentario-texto').value;

    try {
        const response = await fetch(`${API_BASE}/comentarios`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({ pontoId, texto })
        });

        if (response.ok) {
            alert('Comentário salvo com sucesso!');
            document.getElementById('comentario-texto').value = '';
            showPontoDetail(pontoId);
        } else {
            const error = await response.text();
            alert(error);
        }
    } catch (error) {
        console.error('Erro ao salvar comentário:', error);
        alert('Erro ao salvar comentário');
    }
}

function showAddPonto() {
    document.getElementById('add-ponto-modal').style.display = 'block';
}

function closeAddPonto() {
    document.getElementById('add-ponto-modal').style.display = 'none';
}

async function addPonto() {
    const ponto = {
        nome: document.getElementById('ponto-nome').value,
        descricao: document.getElementById('ponto-descricao').value,
        cidade: document.getElementById('ponto-cidade').value,
        estado: document.getElementById('ponto-estado').value,
        pais: document.getElementById('ponto-pais').value,
        endereco: document.getElementById('ponto-endereco').value,
        latitude: document.getElementById('ponto-latitude').value ? parseFloat(document.getElementById('ponto-latitude').value) : null,
        longitude: document.getElementById('ponto-longitude').value ? parseFloat(document.getElementById('ponto-longitude').value) : null
    };

    try {
        const response = await fetch(`${API_BASE}/pontos`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify(ponto)
        });

        if (response.ok) {
            alert('Ponto turístico adicionado com sucesso!');
            closeAddPonto();
            loadPontos();
        } else {
            const error = await response.text();
            alert(error);
        }
    } catch (error) {
        console.error('Erro ao adicionar ponto:', error);
        alert('Erro ao adicionar ponto turístico');
    }
}

async function exportData(formato) {
    try {
        const response = await fetch(`${API_BASE}/pontos/export/${formato}`);
        if (response.ok) {
            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `pontos_turisticos.${formato.toLowerCase()}`;
            document.body.appendChild(a);
            a.click();
            window.URL.revokeObjectURL(url);
            document.body.removeChild(a);
        } else {
            alert('Erro ao exportar dados');
        }
    } catch (error) {
        console.error('Erro ao exportar:', error);
        alert('Erro ao exportar dados');
    }
}

// Inicialização
window.onload = function() {
    if (token) {
        // Tentar validar token
        loadPontos();
    }
    updateAuthUI();
    loadPontos();
};

// Fechar modais ao clicar fora
window.onclick = function(event) {
    const modals = document.getElementsByClassName('modal');
    for (let modal of modals) {
        if (event.target == modal) {
            modal.style.display = 'none';
        }
    }
}


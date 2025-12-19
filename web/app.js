async function fetchQuote() {
  const sel = document.getElementById('quoteMood');
  const mood = sel ? sel.value : '';
  const url = mood ? `/api/quote?mood=${encodeURIComponent(mood)}` : '/api/quote';
  const res = await fetch(url);
  if (!res.ok) return 'Could not fetch quote';
  const data = await res.json();
  return data.quote;
}

async function refreshQuote() {
  const el = document.getElementById('quoteCard');
  el.textContent = 'Loading inspirational quote...';
  const q = await fetchQuote();
  el.textContent = q;
}

async function saveMood() {
  const input = document.getElementById('moodInput');
  const mood = input.value.trim();
  if (!mood) return;
  const res = await fetch('/api/mood', {
    method: 'POST',
    headers: {'Content-Type': 'application/json'},
    body: JSON.stringify({mood})
  });
  if (res.ok) {
    input.value = '';
    await loadMoods();
    toast('Mood saved 👌');
  } else {
    toast('Could not save mood');
  }
}

async function loadMoods() {
  const list = document.getElementById('moodList');
  list.innerHTML = 'Loading...';
  const res = await fetch('/api/moods');
  if (!res.ok) { list.innerHTML = '<li>Cannot load moods</li>'; return; }
  const data = await res.json();
  list.innerHTML = '';
  const moods = data.moods || [];
  for (let i = moods.length - 1; i >= 0; i--) {
    const li = document.createElement('li');
    li.textContent = moods[i];
    li.className = 'py-1 border-b';
    list.appendChild(li);
  }
  if (moods.length === 0) list.innerHTML = '<li>No moods recorded yet</li>';
}

function toast(msg) {
  const el = document.createElement('div');
  el.textContent = msg;
  el.className = 'fixed bottom-6 right-6 bg-black/80 text-white px-4 py-2 rounded shadow-lg';
  document.body.appendChild(el);
  setTimeout(() => el.remove(), 2500);
}

let breatheController = { stop: false };

async function breatheExercise() {
  const status = document.getElementById('breathStatus');
  const startBtn = document.getElementById('startBreathe');
  const stopBtn = document.getElementById('stopBreathe');
  const phases = ['Inhale', 'Hold', 'Exhale'];
  const cycles = 4;
  startBtn.disabled = true;
  stopBtn.disabled = false;
  breatheController.stop = false;
  try {
    for (let i = 0; i < cycles; i++) {
      for (const phase of phases) {
        for (let sec = 4; sec >= 1; sec--) {
          if (breatheController.stop) {
            status.textContent = 'Stopped';
            return;
          }
          status.textContent = `${phase} — ${sec}`;
          await new Promise(r => setTimeout(r, 1000));
        }
      }
    }
    if (!breatheController.stop) status.textContent = 'Done — nice job!';
  } finally {
    startBtn.disabled = false;
    stopBtn.disabled = true;
    breatheController.stop = false;
  }
}

function stopBreathingExercise() {
  breatheController.stop = true;
}

window.addEventListener('load', () => {
  refreshQuote();
  loadMoods();
  document.getElementById('newQuote').addEventListener('click', refreshQuote);
  document.getElementById('saveMood').addEventListener('click', saveMood);
  document.getElementById('startBreathe').addEventListener('click', breatheExercise);
  document.getElementById('stopBreathe').addEventListener('click', stopBreathingExercise);

  // Show server host (if available)
  fetch('/api/health').then(r => r.json()).then(() => {
    document.getElementById('host').textContent = 'localhost:8080';
  }).catch(() => {});
});

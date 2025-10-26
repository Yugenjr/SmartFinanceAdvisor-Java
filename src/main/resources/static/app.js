const form = document.getElementById('advisorForm');
const result = document.getElementById('result');
const loading = document.getElementById('loading');
const output = document.getElementById('output');

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  result.classList.remove('hidden');
  loading.classList.remove('hidden');
  output.innerHTML = '';

  const payload = {
    age: Number(document.getElementById('age').value),
    country: document.getElementById('country').value,
    riskPreference: document.getElementById('risk').value,
    horizon: document.getElementById('horizon').value,
    question: document.getElementById('question').value
  };

  try {
    const resp = await fetch('/api/advice', {
      method: 'POST',
      headers: {'Content-Type':'application/json'},
      body: JSON.stringify(payload)
    });

    if (!resp.ok) throw new Error('Server error');
    const json = await resp.json();

    loading.classList.add('hidden');

    // Render nicely
    let html = `<div class="output-title">🔎 Analysis</div>`;
    html += `<div>Intent: <strong>${json.parsedIntent}</strong></div>`;
    html += `<hr/>`;
    html += `<div class="output-title">💡 Advice</div>`;
    html += `<div class="output">${json.advice.map(a => `<p>• ${a}</p>`).join('')}</div>`;
    html += `<hr/>`;
    html += `<div class="output-title">⚖️ Legality</div>`;
    html += `<div>Verdict: <strong>${json.legalityVerdict.verdict} (${Math.round(json.legalityVerdict.confidence*100)}%)</strong></div>`;
    html += `<div>Rationale: ${json.legalityVerdict.rationale}</div>`;

    output.innerHTML = html;
  } catch (err) {
    loading.classList.add('hidden');
    output.innerHTML = '<div class="output">⚠️ Error fetching advice. Try again later.</div>';
  }
});

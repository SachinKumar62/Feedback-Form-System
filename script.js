document.addEventListener('DOMContentLoaded', () => {
  const form = document.getElementById('feedbackForm');
  const msg = document.getElementById('message');

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    msg.textContent = '';

    const data = {
      name: form.name.value.trim(),
      email: form.email.value.trim(),
      category: form.category.value,
      rating: parseInt(form.rating.value, 10),
      comments: form.comments.value.trim()
    };

    const errors = [];
    if (!data.name) errors.push('Name is required.');
    if (!/^\S+@\S+\.\S+$/.test(data.email)) errors.push('Valid email required.');
    if (!Number.isInteger(data.rating) || data.rating < 1 || data.rating > 5) errors.push('Rating must be 1 to 5.');

    if (errors.length) {
      msg.textContent = errors.join(' ');
      msg.style.color = 'crimson';
      return;
    }

    try {
      const resp = await fetch('http://localhost:8080/submit', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
      });
      if (!resp.ok) throw new Error(await resp.text());
      const result = await resp.json();
      msg.textContent = result.message || 'Submitted successfully!';
      msg.style.color = 'green';
      form.reset();
    } catch (err) {
      msg.textContent = 'Submission failed: ' + err.message;
      msg.style.color = 'crimson';
    }
  });
});

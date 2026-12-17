(() => {
  const $ = (selector) => document.querySelector(selector);
  const translations = {
    en: {
      visualEyebrow:'A LITTLE CLOSER, EVERY DAY', visualTitle:'Your world is better together.',
      visualCopy:'A thoughtful space for real conversations, shared moments and people who make life brighter.',
      previewText:'Collect little moments. Make room for meaningful connections. ✨', footerTag:'A calmer corner of your internet.',
      formKicker:'YOUR PEOPLE ARE RIGHT HERE', loginTitle:'Welcome back', loginSubtitle:'Sign in to pick up where the good things happen.',
      registerTitle:'Find your people', registerSubtitle:'Create your account and make this space yours.',
      signIn:'Sign in', createAccount:'Create account', displayName:'Your name', username:'Username', email:'Email address', password:'Password',
      namePlaceholder:'How should we call you?', usernamePlaceholder:'your.username', emailPlaceholder:'you@example.com', passwordPlaceholder:'At least 8 characters',
      secureNote:'Your space is private. Sign in to continue.', legalPrefix:'By continuing, you agree to our', terms:'Terms', and:'and', privacy:'Privacy Policy',
      signingIn:'Signing in…', creating:'Creating account…', genericError:'Something went wrong. Please try again.', showPassword:'Show password', hidePassword:'Hide password'
    },
    fa: {
      visualEyebrow:'هر روز، کمی نزدیک‌تر', visualTitle:'دنیا در کنار هم زیباتر است.',
      visualCopy:'فضایی دلنشین برای گفتگوهای واقعی، لحظه‌های مشترک و آدم‌هایی که زندگی را روشن‌تر می‌کنند.',
      previewText:'لحظه‌های کوچک را جمع کنید و برای ارتباط‌های ارزشمند جا باز کنید. ✨', footerTag:'گوشه‌ای آرام‌تر از دنیای اینترنت.',
      formKicker:'آدم‌های مورد علاقه‌تان همین‌جا هستند', loginTitle:'خوش برگشتی', loginSubtitle:'وارد شوید و ارتباط‌های خوبتان را ادامه دهید.',
      registerTitle:'آدم‌های خودت را پیدا کن', registerSubtitle:'حساب کاربری بساز و این فضا را متعلق به خودت کن.',
      signIn:'ورود', createAccount:'ایجاد حساب', displayName:'نام شما', username:'نام کاربری', email:'آدرس ایمیل', password:'رمز عبور',
      namePlaceholder:'دوست دارید با چه نامی صدایتان کنیم؟', usernamePlaceholder:'نام‌کاربری‌شما', emailPlaceholder:'you@example.com', passwordPlaceholder:'حداقل ۸ نویسه',
      secureNote:'فضای شما خصوصی است. برای ادامه وارد شوید.', legalPrefix:'با ادامه دادن، با', terms:'شرایط استفاده', and:'و', privacy:'سیاست حریم خصوصی',
      signingIn:'در حال ورود…', creating:'در حال ساخت حساب…', genericError:'مشکلی رخ داد. دوباره تلاش کنید.', showPassword:'نمایش رمز عبور', hidePassword:'پنهان کردن رمز عبور'
    }
  };
  let language = localStorage.getItem('ashkan-lang') || 'en';
  let mode = 'login';

  function applyLanguage() {
    const words = translations[language];
    document.documentElement.lang = language;
    document.documentElement.dir = language === 'fa' ? 'rtl' : 'ltr';
    document.querySelectorAll('[data-i18n]').forEach((element) => {
      const key = element.dataset.i18n;
      if (words[key]) element.textContent = words[key];
    });
    $('#display-name').placeholder = words.namePlaceholder;
    $('#username').placeholder = words.usernamePlaceholder;
    $('#email').placeholder = words.emailPlaceholder;
    $('#password').placeholder = words.passwordPlaceholder;
    $('#language-toggle').textContent = language === 'en' ? 'فا' : 'EN';
    $('#password-toggle').ariaLabel = $('#password').type === 'password' ? words.showPassword : words.hidePassword;
    updateMode();
  }

  function updateMode() {
    const registering = mode === 'register';
    $('#login-tab').classList.toggle('active', !registering);
    $('#register-tab').classList.toggle('active', registering);
    $('#login-tab').setAttribute('aria-selected', String(!registering));
    $('#register-tab').setAttribute('aria-selected', String(registering));
    $('#display-field').classList.toggle('hidden', !registering);
    $('#email-field').classList.toggle('hidden', !registering);
    $('#display-name').required = registering;
    $('#email').required = registering;
    $('#form-title').textContent = translations[language][registering ? 'registerTitle' : 'loginTitle'];
    $('#form-subtitle').textContent = translations[language][registering ? 'registerSubtitle' : 'loginSubtitle'];
    $('#submit-button span:first-child').textContent = translations[language][registering ? 'createAccount' : 'signIn'];
    $('#password').autocomplete = registering ? 'new-password' : 'current-password';
    $('#form-error').textContent = '';
  }

  $('#login-tab').addEventListener('click', () => { mode = 'login'; updateMode(); });
  $('#register-tab').addEventListener('click', () => { mode = 'register'; updateMode(); });
  $('#language-toggle').addEventListener('click', () => {
    language = language === 'en' ? 'fa' : 'en';
    localStorage.setItem('ashkan-lang', language);
    applyLanguage();
  });
  $('#theme-toggle').addEventListener('click', () => {
    const dark = !document.body.classList.contains('dark');
    document.body.classList.toggle('dark', dark);
    localStorage.setItem('ashkan-theme', dark ? 'dark' : 'light');
    $('#theme-toggle').textContent = dark ? '☀' : '☾';
  });
  $('#password-toggle').addEventListener('click', () => {
    const input = $('#password');
    input.type = input.type === 'password' ? 'text' : 'password';
    applyLanguage();
  });

  $('#auth-form').addEventListener('submit', async (event) => {
    event.preventDefault();
    const button = $('#submit-button');
    const error = $('#form-error');
    const words = translations[language];
    error.textContent = '';
    if (!$('#auth-form').reportValidity()) return;
    const payload = {
      username: $('#username').value.trim(),
      password: $('#password').value,
      email: $('#email').value.trim(),
      displayName: $('#display-name').value.trim()
    };
    button.disabled = true;
    button.querySelector('span:first-child').textContent = words[mode === 'register' ? 'creating' : 'signingIn'];
    try {
      const response = await fetch(`/api/auth/${mode}`, {
        method: 'POST', credentials: 'same-origin',
        headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
        body: JSON.stringify(payload)
      });
      const result = await response.json().catch(() => ({}));
      if (!response.ok) throw new Error(result.error || words.genericError);
      window.location.replace('/');
    } catch (exception) {
      error.textContent = exception.message || words.genericError;
      button.disabled = false;
      button.querySelector('span:first-child').textContent = words[mode === 'register' ? 'createAccount' : 'signIn'];
    }
  });

  document.body.classList.toggle('dark', localStorage.getItem('ashkan-theme') === 'dark');
  $('#theme-toggle').textContent = document.body.classList.contains('dark') ? '☀' : '☾';
  applyLanguage();
})();

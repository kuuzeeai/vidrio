// Runs the app's scripts in the top page; only the app can send them
if (window.top === window) {
  let port = null;
  let watching = false;
  let retries = 5;
  window.safariPasswords = {
    postMessage: message => port && port.postMessage({ type: 'password', message })
  };
  const connect = () => {
    const current = browser.runtime.connectNative('vidrio');
    port = current;
    current.onMessage.addListener(msg => {
      if (msg.once) {
        if (watching) return;
        watching = true;
      }
      let value = null;
      try { value = eval(msg.js); } catch (e) { console.error(e); }
      if (msg.id) current.postMessage({ type: 'result', id: msg.id, value: JSON.stringify(value === undefined ? null : value) });
    });
    // The app may not be listening yet on the very first page
    current.onDisconnect.addListener(() => {
      if (port === current && retries-- > 0) setTimeout(connect, 500);
    });
  };
  addEventListener('pageshow', e => {
    if (!e.persisted) return;
    const old = port;
    connect();
    if (old) old.disconnect();
  });
  connect();
}

(function () {
  if (typeof window === 'undefined' || typeof window.fetch !== 'function') {
    return
  }

  var SCHEME_NAME = 'bearerAuth'
  var originalFetch = window.fetch.bind(window)

  function applyBearerToken(token) {
    if (!token || !window.ui) {
      return
    }
    if (typeof window.ui.preauthorizeApiKey === 'function') {
      window.ui.preauthorizeApiKey(SCHEME_NAME, token)
    } else if (window.ui.authActions && typeof window.ui.authActions.authorize === 'function') {
      window.ui.authActions.authorize({
        bearerAuth: {
          name: SCHEME_NAME,
          schema: { type: 'http', scheme: 'bearer', bearerFormat: 'JWT' },
          value: token,
        },
      })
    }
  }

  function clearBearerToken() {
    if (window.ui && window.ui.authActions && typeof window.ui.authActions.logout === 'function') {
      window.ui.authActions.logout([SCHEME_NAME])
    }
  }

  window.fetch = function (input, init) {
    var url = typeof input === 'string' ? input : (input && input.url) || ''
    var method = ((init && init.method) || (input && input.method) || 'GET').toUpperCase()

    return originalFetch(input, init).then(function (response) {
      if (method === 'POST' && response && response.ok) {
        if (url.indexOf('/api/auth/login') !== -1 || url.indexOf('/api/auth/refresh') !== -1) {
          response
            .clone()
            .json()
            .then(function (payload) {
              if (payload && typeof payload.token === 'string' && payload.token.length > 0) {
                applyBearerToken(payload.token)
              }
            })
            .catch(function () {
              // Ignore non-JSON payloads
            })
        } else if (
          url.indexOf('/api/auth/logout') !== -1 ||
          url.indexOf('/api/auth/change-password') !== -1
        ) {
          clearBearerToken()
        }
      }
      return response
    })
  }
})()

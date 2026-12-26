(function (globalScope) {
  "use strict";

  var callbackRegistry = Object.create(null);
  var nextRequestSequence = 1;

  function safeInvoke(fn, payload) {
    if (typeof fn === "function") {
      try {
        fn(payload);
      } catch (_cbErr) {
        // Keep ad pipeline resilient if a caller callback throws
      }
    }
  }

  function createRequestId(prefix) {
    var id = (prefix || "ad") + "_" + nextRequestSequence;
    nextRequestSequence += 1;
    return id;
  }

  var CreatorPaisaAdMob = {
    appName: "Creator Paisa",
    platform: "Android",
    appId: "ca-app-pub-5121903007168406~6217655940",
    bannerAdUnitId: "ca-app-pub-5121903007168406/6026087253",
    shortsAdUnitId: "ca-app-pub-5121903007168406/9876543210",
    videoInterstitialAdUnitId: "ca-app-pub-3940256099942544/1033173712",
    previewLabel: "AdMob Banner Preview (320x50) \u2022 Test/Preview Mode",
    videoPlaybackPolicy: {
      preRollEnabled: true,
      midRollIntervalSeconds: 600,
      postRollEnabled: true,
      durationSeconds: 30
    },
    shortsAdPolicy: {
      intervalSwipes: 10,
      durationSeconds: 30,
      adUnitId: "ca-app-pub-5121903007168406/9876543210"
    },

    isNativeBridgeAvailable: function () {
      try {
        return Boolean(
          typeof globalScope !== "undefined" &&
            globalScope.AndroidAdMob &&
            typeof globalScope.AndroidAdMob.showBanner === "function"
        );
      } catch (_err) {
        return false;
      }
    },

    isNativeInterstitialBridgeAvailable: function () {
      try {
        return Boolean(
          typeof globalScope !== "undefined" &&
            globalScope.AndroidAdMob &&
            typeof globalScope.AndroidAdMob.showInterstitial === "function"
        );
      } catch (_err) {
        return false;
      }
    },

    notifyAdEvent: function (eventType, requestId, payload) {
      var entry = requestId ? callbackRegistry[requestId] : null;
      if (!entry) {
        return false;
      }
      var eventPayload = payload || {
        requestId: requestId,
        event: eventType
      };
      if (eventType === "opened") {
        safeInvoke(entry.onAdOpened, eventPayload);
      } else if (eventType === "closed") {
        safeInvoke(entry.onAdClosed, eventPayload);
        delete callbackRegistry[requestId];
      } else if (eventType === "completed") {
        safeInvoke(entry.onAdCompleted, eventPayload);
        safeInvoke(entry.onAdClosed, eventPayload);
        delete callbackRegistry[requestId];
      } else if (eventType === "failed") {
        safeInvoke(entry.onAdFailed, eventPayload);
        safeInvoke(entry.onAdClosed, eventPayload);
        delete callbackRegistry[requestId];
      }
      return true;
    },

    showBanner: function (adUnitId) {
      var targetAdUnitId =
        typeof adUnitId === "string" && adUnitId.trim().length > 0
          ? adUnitId.trim()
          : this.bannerAdUnitId;

      if (this.isNativeBridgeAvailable()) {
        try {
          globalScope.AndroidAdMob.showBanner(targetAdUnitId);
          return {
            mode: "native",
            appId: this.appId,
            adUnitId: targetAdUnitId,
            rendered: true
          };
        } catch (_bridgeErr) {
          // Gracefully fall back to preview mode if native bridge call fails
        }
      }

      return {
        mode: "preview",
        appId: this.appId,
        adUnitId: targetAdUnitId,
        label: this.previewLabel,
        width: 320,
        height: 50,
        rendered: true
      };
    },

    hideBanner: function () {
      try {
        if (
          typeof globalScope !== "undefined" &&
          globalScope.AndroidAdMob &&
          typeof globalScope.AndroidAdMob.hideBanner === "function"
        ) {
          globalScope.AndroidAdMob.hideBanner();
        }
      } catch (_err) {
        // Ignore bridge errors in browser / preview environment
      }
      return { visible: false };
    },

    showInterstitial: function (adUnitId, placement, callbacks) {
      var resolvedPlacement =
        typeof placement === "string" && placement.trim().length > 0
          ? placement.trim()
          : "general";
      var defaultUnit =
        resolvedPlacement === "shorts"
          ? this.shortsAdUnitId
          : this.videoInterstitialAdUnitId;
      var targetAdUnitId =
        typeof adUnitId === "string" && adUnitId.trim().length > 0
          ? adUnitId.trim()
          : defaultUnit;
      var requestId = createRequestId(resolvedPlacement);
      var cb = callbacks || {};

      callbackRegistry[requestId] = {
        onAdOpened: cb.onAdOpened,
        onAdClosed: cb.onAdClosed,
        onAdCompleted: cb.onAdCompleted,
        onAdFailed: cb.onAdFailed
      };

      if (this.isNativeInterstitialBridgeAvailable()) {
        try {
          safeInvoke(cb.onAdOpened, {
            mode: "native",
            placement: resolvedPlacement,
            adUnitId: targetAdUnitId,
            requestId: requestId
          });
          globalScope.AndroidAdMob.showInterstitial(
            targetAdUnitId,
            resolvedPlacement,
            requestId
          );
          return {
            mode: "native",
            placement: resolvedPlacement,
            adUnitId: targetAdUnitId,
            requestId: requestId,
            rendered: true
          };
        } catch (bridgeErr) {
          this.notifyAdEvent("failed", requestId, {
            placement: resolvedPlacement,
            adUnitId: targetAdUnitId,
            error: String(bridgeErr && bridgeErr.message ? bridgeErr.message : bridgeErr)
          });
        }
      }

      return this.renderMockInterstitialOverlay(
        targetAdUnitId,
        resolvedPlacement,
        requestId
      );
    },

    showPreRollAd: function (callbacks) {
      return this.showInterstitial(this.videoInterstitialAdUnitId, "pre_roll", callbacks);
    },

    showMidRollAd: function (callbacks) {
      return this.showInterstitial(this.videoInterstitialAdUnitId, "mid_roll", callbacks);
    },

    showPostRollAd: function (callbacks) {
      return this.showInterstitial(this.videoInterstitialAdUnitId, "post_roll", callbacks);
    },

    showShortsAd: function (callbacks) {
      return this.showInterstitial(this.shortsAdUnitId, "shorts", callbacks);
    },

    renderMockInterstitialOverlay: function (adUnitId, placement, requestId) {
      var self = this;
      var durationSeconds = this.shortsAdPolicy && this.shortsAdPolicy.durationSeconds
        ? this.shortsAdPolicy.durationSeconds
        : 30;
      var payload = {
        mode: "preview",
        appId: this.appId,
        placement: placement,
        adUnitId: adUnitId,
        requestId: requestId,
        durationSeconds: durationSeconds,
        rendered: true
      };

      self.notifyAdEvent("opened", requestId, payload);

      if (typeof document === "undefined" || !document.body) {
        self.notifyAdEvent("completed", requestId, payload);
        return payload;
      }

      var existing = document.getElementById("creator-paisa-mock-ad-overlay");
      if (existing && existing.parentNode) {
        existing.parentNode.removeChild(existing);
      }

      var overlay = document.createElement("div");
      overlay.id = "creator-paisa-mock-ad-overlay";
      overlay.setAttribute("data-admob-mode", "preview");
      overlay.setAttribute("data-admob-placement", placement);
      overlay.style.position = "fixed";
      overlay.style.inset = "0";
      overlay.style.zIndex = "99999";
      overlay.style.backgroundColor = "rgba(9, 11, 16, 0.96)";
      overlay.style.color = "#E6ECF8";
      overlay.style.display = "flex";
      overlay.style.flexDirection = "column";
      overlay.style.alignItems = "center";
      overlay.style.justifyContent = "center";
      overlay.style.padding = "24px";
      overlay.style.fontFamily = "sans-serif";

      var card = document.createElement("div");
      card.style.maxWidth = "380px";
      card.style.width = "100%";
      card.style.backgroundColor = "#161B26";
      card.style.border = "1px solid #293145";
      card.style.borderRadius = "18px";
      card.style.padding = "20px";
      card.style.textAlign = "center";

      var badge = document.createElement("div");
      badge.textContent = "ADMOB PREVIEW \u2022 " + placement.toUpperCase();
      badge.style.display = "inline-block";
      badge.style.padding = "4px 10px";
      badge.style.borderRadius = "999px";
      badge.style.backgroundColor = "rgba(255, 138, 0, 0.18)";
      badge.style.color = "#F4C542";
      badge.style.fontSize = "11px";
      badge.style.fontWeight = "700";
      badge.style.marginBottom = "12px";

      var title = document.createElement("div");
      title.textContent = "Mock Ad Overlay (Preview Mode)";
      title.style.fontSize = "18px";
      title.style.fontWeight = "700";
      title.style.marginBottom = "6px";

      var unitLine = document.createElement("div");
      unitLine.textContent = "Ad Unit: " + adUnitId;
      unitLine.style.fontSize = "12px";
      unitLine.style.color = "#A9B4C9";
      unitLine.style.marginBottom = "16px";
      unitLine.style.wordBreak = "break-all";

      var remainingSeconds = durationSeconds;
      var timerLine = document.createElement("div");
      timerLine.textContent = "Resuming content automatically in " + remainingSeconds + "s";
      timerLine.style.fontSize = "12px";
      timerLine.style.color = "#9AA6BE";
      timerLine.style.marginBottom = "12px";

      var closeBtn = document.createElement("button");
      closeBtn.type = "button";
      closeBtn.textContent = "Skip Ad & Resume";
      closeBtn.style.backgroundColor = "#FF6B2C";
      closeBtn.style.color = "#FFFFFF";
      closeBtn.style.border = "none";
      closeBtn.style.borderRadius = "999px";
      closeBtn.style.padding = "10px 20px";
      closeBtn.style.fontSize = "13px";
      closeBtn.style.fontWeight = "700";
      closeBtn.style.cursor = "pointer";

      var timerId = null;
      var finishOverlay = function () {
        if (timerId !== null) {
          clearInterval(timerId);
          timerId = null;
        }
        if (overlay.parentNode) {
          overlay.parentNode.removeChild(overlay);
        }
        self.notifyAdEvent("completed", requestId, payload);
      };

      closeBtn.onclick = finishOverlay;

      if (typeof setInterval === "function") {
        timerId = setInterval(function () {
          remainingSeconds -= 1;
          if (remainingSeconds <= 0) {
            finishOverlay();
          } else {
            timerLine.textContent = "Resuming content automatically in " + remainingSeconds + "s";
          }
        }, 1000);
      }

      card.appendChild(badge);
      card.appendChild(title);
      card.appendChild(unitLine);
      card.appendChild(timerLine);
      card.appendChild(closeBtn);
      overlay.appendChild(card);
      document.body.appendChild(overlay);

      return payload;
    },

    mountPreviewBanner: function (containerElement) {
      if (!containerElement || typeof document === "undefined") {
        return this.showBanner(this.bannerAdUnitId);
      }
      var result = this.showBanner(this.bannerAdUnitId);
      if (result.mode === "preview") {
        containerElement.setAttribute("data-admob-mode", "preview");
        containerElement.style.backgroundColor = "#12151D";
        containerElement.style.borderTop = "1px solid #272D3D";
        containerElement.style.height = "50px";
        containerElement.style.width = "100%";
        containerElement.style.display = "flex";
        containerElement.style.alignItems = "center";
        containerElement.style.justifyContent = "center";
        containerElement.style.boxSizing = "border-box";
        containerElement.textContent = this.previewLabel;
        containerElement.style.color = "#C9D1E1";
        containerElement.style.fontSize = "12px";
        containerElement.style.fontFamily = "sans-serif";
      }
      return result;
    }
  };

  if (typeof globalScope !== "undefined") {
    globalScope.CreatorPaisaAdMob = CreatorPaisaAdMob;
  }
  if (typeof module !== "undefined" && module.exports) {
    module.exports = CreatorPaisaAdMob;
  }
})(typeof window !== "undefined" ? window : globalThis);

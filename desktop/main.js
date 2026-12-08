const { app, BrowserWindow, shell, dialog } = require('electron');
const path = require('path');

function createWindow() {
  const win = new BrowserWindow({
    width: 1180,
    height: 820,
    minWidth: 360,
    minHeight: 600,
    autoHideMenuBar: true,
    backgroundColor: '#f3f7f7',
    webPreferences: {
      nodeIntegration: false,
      contextIsolation: true,
      sandbox: true
    }
  });

  // Packaged builds contain the web app inside desktop/web.
  // During local development, load the repository-level web folder.
  const indexPath = app.isPackaged
    ? path.join(__dirname, 'web', 'index.html')
    : path.join(__dirname, '..', 'web', 'index.html');

  win.webContents.on('did-finish-load', () => {
    // Keep the Finance / Other Accounts shortcut visible in every Windows installer build.
    win.webContents.executeJavaScript("document.body.classList.add('windows-installer')");
    win.webContents.insertCSS(`
      body.windows-installer { padding-bottom: 110px !important; }
      body.windows-installer .main-nav {
        grid-template-columns: repeat(6, minmax(0, 1fr)) !important;
      }
      body.windows-installer .main-nav button[data-tab="finance"] {
        display: flex !important;
        visibility: visible !important;
      }
      @media (max-width: 700px) {
        body.windows-installer { padding-bottom: 170px !important; }
        body.windows-installer .main-nav {
          grid-template-columns: repeat(3, minmax(0, 1fr)) !important;
        }
      }
    `);
  });

  win.loadFile(indexPath).catch((error) => {
    console.error('Unable to load Hisab – Duniya & Akhirat:', error);
    dialog.showErrorBox(
      'Hisab – Duniya & Akhirat could not start',
      `The application files could not be found.\n\nExpected: ${indexPath}\n\n${error.message}`
    );
  });

  win.webContents.setWindowOpenHandler(({ url }) => {
    if (url.startsWith('https://') || url.startsWith('http://')) shell.openExternal(url);
    return { action: 'deny' };
  });

  win.webContents.on('will-navigate', (event, url) => {
    if (!url.startsWith('file://')) {
      event.preventDefault();
      if (url.startsWith('https://') || url.startsWith('http://')) shell.openExternal(url);
    }
  });
}

app.whenReady().then(() => {
  app.setAppUserModelId('com.amarhisab.desktop');
  createWindow();
  app.on('activate', () => {
    if (BrowserWindow.getAllWindows().length === 0) createWindow();
  });
});

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin') app.quit();
});
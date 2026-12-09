import React from 'react';
import { createRoot } from 'react-dom/client';
import { App } from './App.jsx';
import { auth } from './auth.js';
import { createApi } from './api.js';
import './styles.css';
createRoot(document.getElementById('root')).render(<App auth={auth} api={createApi(auth)} />);

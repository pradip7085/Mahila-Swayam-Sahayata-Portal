import { createContext, useContext, useState } from 'react';
import translations from '../utils/translations';

const LanguageContext = createContext(null);

export function LanguageProvider({ children }) {
  const [language, setLanguage] = useState(() => localStorage.getItem('mssp_lang') || 'en');

  const toggleLanguage = (nextLang) => {
    const chosen = nextLang || (language === 'en' ? 'mr' : 'en');
    setLanguage(chosen);
    localStorage.setItem('mssp_lang', chosen);
  };

  const t = translations[language] || translations.en;

  return (
    <LanguageContext.Provider value={{ language, setLanguage: toggleLanguage, t }}>
      {children}
    </LanguageContext.Provider>
  );
}

export function useLanguage() {
  const ctx = useContext(LanguageContext);
  if (!ctx) throw new Error('useLanguage must be used within LanguageProvider');
  return ctx;
}

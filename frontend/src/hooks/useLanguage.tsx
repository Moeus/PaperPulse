import { createContext, useContext, useEffect, useState } from 'react'
import type { ReactNode } from 'react'

type Language = 'zh' | 'en'
type LanguageContextValue = {
  language: Language
  setLanguage: (language: Language) => void
  tr: (zh: string, en: string) => string
}

const LanguageContext = createContext<LanguageContextValue | null>(null)

export function LanguageProvider({ children }: { children: ReactNode }) {
  const [language, setLanguage] = useState<Language>(
    localStorage.getItem('paperpulse.language') === 'en' ? 'en' : 'zh',
  )
  useEffect(() => {
    localStorage.setItem('paperpulse.language', language)
    document.documentElement.lang = language === 'zh' ? 'zh-CN' : 'en'
  }, [language])
  return (
    <LanguageContext.Provider
      value={{ language, setLanguage, tr: (zh, en) => (language === 'zh' ? zh : en) }}
    >
      {children}
    </LanguageContext.Provider>
  )
}

export function useLanguage() {
  const value = useContext(LanguageContext)
  if (!value) throw new Error('LanguageProvider is missing')
  return value
}

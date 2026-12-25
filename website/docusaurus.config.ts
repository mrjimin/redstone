import type {Config} from '@docusaurus/types';
import type * as Preset from '@docusaurus/preset-classic';
import {themes} from 'prism-react-renderer';

const repository = 'https://github.com/mrjimin/redstone';
const korean = process.env.DOCUSAURUS_CURRENT_LOCALE === 'ko';

const config: Config = {
  title: 'Redstone',
  tagline: korean ? 'Paper 플러그인을 위한 Spring 스타일 프레임워크' : 'Spring-style framework for Paper plugins',
  favicon: 'img/favicon.svg',
  url: 'https://mrjimin.github.io',
  baseUrl: '/redstone/',
  organizationName: 'mrjimin',
  projectName: 'redstone',
  onBrokenLinks: 'throw',
  i18n: {
    defaultLocale: 'en',
    locales: ['en', 'ko'],
    localeConfigs: {en: {label: 'English'}, ko: {label: '한국어'}},
  },
  presets: [
    [
      'classic',
      {
        docs: {sidebarPath: './sidebars.ts', editUrl: `${repository}/tree/main/website/`},
        blog: false,
        theme: {customCss: './src/css/custom.css'},
      } satisfies Preset.Options,
    ],
  ],
  themeConfig: {
    image: korean ? 'img/social-preview.ko.png' : 'img/social-preview.png',
    colorMode: {defaultMode: 'dark', respectPrefersColorScheme: true},
    navbar: {
      title: 'Redstone',
      logo: {alt: 'Redstone logo', src: 'img/logo.svg'},
      items: [
        {type: 'docSidebar', sidebarId: 'docs', position: 'left', label: 'Docs'},
        {type: 'localeDropdown', position: 'right'},
        {href: repository, label: 'GitHub', position: 'right'},
      ],
    },
    footer: {
      style: 'dark',
      links: [
        {label: 'Gradle Plugin Portal', href: 'https://plugins.gradle.org/plugin/io.github.mrjimin.redstone'},
        {label: 'JetBrains Marketplace', href: 'https://plugins.jetbrains.com/plugin/37711-redstone'},
        {label: 'GitHub', href: repository},
      ],
      copyright: 'Redstone · Apache-2.0 · Not affiliated with Mojang, Microsoft, PaperMC or Spring.',
    },
    prism: {
      theme: themes.github,
      darkTheme: themes.vsDark,
      additionalLanguages: ['java', 'kotlin', 'yaml', 'properties', 'bash'],
    },
  } satisfies Preset.ThemeConfig,
};

export default config;

import type {ReactNode} from 'react';
import Link from '@docusaurus/Link';
import Translate, {translate} from '@docusaurus/Translate';
import useBaseUrl from '@docusaurus/useBaseUrl';
import CodeBlock from '@theme/CodeBlock';
import Layout from '@theme/Layout';
import styles from './index.module.css';

const sample = `@RedstoneApplication
class MyPlugin : RedstonePlugin()

@CommandController("home")
class HomeCommand(private val homes: HomeService) {
    @CommandMapping("add")
    fun add(player: Player, name: String) {
        homes.add(player.uniqueId, name)
    }
}`;

type Feature = {tag: string; title: string; text: string};

function features(): Feature[] {
  return [
    {
      tag: '@Service',
      title: translate({id: 'home.di.title', message: 'Dependency injection'}),
      text: translate({id: 'home.di.text', message: 'Component scanning and constructor injection, the way you know it from Spring.'}),
    },
    {
      tag: '@CommandMapping',
      title: translate({id: 'home.cmd.title', message: 'Annotation commands'}),
      text: translate({id: 'home.cmd.text', message: 'Brigadier commands with tab completion, permissions and cooldowns.'}),
    },
    {
      tag: '@ConfigurationProperties',
      title: translate({id: 'home.cfg.title', message: 'Typed configuration'}),
      text: translate({id: 'home.cfg.text', message: 'YAML bound to data classes, with defaults and clear errors.'}),
    },
    {
      tag: '@Scheduled',
      title: translate({id: 'home.task.title', message: 'Coroutine scheduler'}),
      text: translate({id: 'home.task.text', message: 'Background tasks that hop to the main thread when needed.'}),
    },
  ];
}

export default function Home(): ReactNode {
  return (
    <Layout
      description={translate({id: 'home.tagline', message: 'Spring-style framework for Paper plugins'})}>
      <header className={styles.hero}>
        <img className={styles.mark} src={useBaseUrl('/img/logo.svg')} alt="" />
        <h1 className={styles.title}>REDSTONE</h1>
        <p className={styles.tagline}>
          <Translate id="home.tagline">Spring-style framework for Paper plugins</Translate>
        </p>
        <p className={styles.boot}>
          &gt; Started MyPlugin in 42 ms
          <span className={styles.cursor} />
        </p>
        <div className={styles.buttons}>
          <Link className={styles.primary} to="/docs/getting-started">
            <Translate id="home.start">Get started</Translate>
          </Link>
          <Link to="/docs/intro">
            <Translate id="home.learn">What is Redstone?</Translate>
          </Link>
        </div>
      </header>
      <main className="container margin-vert--xl">
        <section className={styles.features}>
          {features().map(({tag, title, text}) => (
            <article key={tag} className={styles.card}>
              <code>{tag}</code>
              <h2>{title}</h2>
              <p>{text}</p>
            </article>
          ))}
        </section>
        <section className={styles.sample}>
          <CodeBlock language="kotlin">{sample}</CodeBlock>
        </section>
      </main>
    </Layout>
  );
}

import { createApp, h } from 'vue'

createApp({
  render: () =>
    h('main', [
      h('img', { src: '/images/hero.jpg', alt: '오늘의 상품' }),
      h('h1', 'demo-shop'),
    ]),
}).mount('#app')

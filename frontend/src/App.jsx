import { useEffect, useMemo, useState } from 'react'
import { shopApi } from './api'

const currency = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 })
const formatPrice = (value) => currency.format(value || 0)
const tomorrow = () => { const d = new Date(); d.setDate(d.getDate() + 1); return d.toISOString().slice(0, 10) }

function Icon({ name, size = 20 }) {
  const common = { width: size, height: size, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 1.8, strokeLinecap: 'round', strokeLinejoin: 'round', 'aria-hidden': true }
  const paths = {
    bag: <><path d="M6 8h12l1 13H5L6 8Z" /><path d="M9 8a3 3 0 0 1 6 0" /></>,
    search: <><circle cx="11" cy="11" r="6" /><path d="m20 20-4.2-4.2" /></>,
    plus: <><path d="M12 5v14M5 12h14" /></>,
    minus: <path d="M5 12h14" />,
    close: <><path d="m18 6-12 12M6 6l12 12" /></>,
    arrow: <><path d="M5 12h13" /><path d="m14 7 5 5-5 5" /></>,
    leaf: <><path d="M20 4C10 4 4 9 4 16c0 2 1 4 3 4 7 0 12-6 13-16Z" /><path d="M4 20c3-5 7-8 12-10" /></>,
    heart: <path d="M20.8 4.6a5.5 5.5 0 0 0-7.8 0L12 5.7l-1.1-1.1a5.5 5.5 0 0 0-7.8 7.8L12 21l8.9-8.6a5.5 5.5 0 0 0-.1-7.8Z" />,
    check: <path d="m5 12 4.2 4.2L19 6.5" />,
    truck: <><path d="M3 6h11v11H3zM14 10h4l3 3v4h-7z" /><circle cx="7" cy="18" r="2" /><circle cx="18" cy="18" r="2" /></>,
    spark: <path d="m12 2 1.7 6.3L20 10l-6.3 1.7L12 18l-1.7-6.3L4 10l6.3-1.7L12 2Z" />
  }
  return <svg {...common}>{paths[name]}</svg>
}

function App() {
  const [products, setProducts] = useState([])
  const [categories, setCategories] = useState([])
  const [category, setCategory] = useState('')
  const [search, setSearch] = useState('')
  const [sort, setSort] = useState('featured')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [cartOpen, setCartOpen] = useState(false)
  const [checkoutOpen, setCheckoutOpen] = useState(false)
  const [successOrder, setSuccessOrder] = useState(null)
  const [toast, setToast] = useState('')
  const [cart, setCart] = useState(() => { try { return JSON.parse(localStorage.getItem('cc-cart')) || [] } catch { return [] } })

  useEffect(() => localStorage.setItem('cc-cart', JSON.stringify(cart)), [cart])
  useEffect(() => { shopApi.categories().then(setCategories).catch(() => {}) }, [])
  useEffect(() => {
    const controller = new AbortController()
    setLoading(true); setError('')
    const timer = setTimeout(() => {
      shopApi.products({ category, search, sort })
        .then((data) => { if (!controller.signal.aborted) setProducts(data) })
        .catch((e) => { if (!controller.signal.aborted) setError(e.message) })
        .finally(() => { if (!controller.signal.aborted) setLoading(false) })
    }, search ? 250 : 0)
    return () => { controller.abort(); clearTimeout(timer) }
  }, [category, search, sort])
  useEffect(() => { if (!toast) return; const t = setTimeout(() => setToast(''), 2800); return () => clearTimeout(t) }, [toast])

  const subtotal = useMemo(() => cart.reduce((sum, item) => sum + item.price * item.quantity, 0), [cart])
  const deliveryFee = subtotal >= 999 || subtotal === 0 ? 0 : 99
  const totalItems = cart.reduce((sum, item) => sum + item.quantity, 0)

  function addToCart(product) {
    if (!product.stock) return
    setCart((current) => {
      const existing = current.find((item) => item.id === product.id)
      if (existing) return current.map((item) => item.id === product.id ? { ...item, quantity: Math.min(item.quantity + 1, product.stock) } : item)
      return [...current, { ...product, quantity: 1 }]
    })
    setToast(`${product.name} added to your bag`)
  }
  function changeQuantity(id, amount) {
    setCart((current) => current.flatMap((item) => {
      if (item.id !== id) return [item]
      const quantity = Math.min(item.stock, item.quantity + amount)
      return quantity > 0 ? [{ ...item, quantity }] : []
    }))
  }
  function jumpToCollection() { document.getElementById('collection')?.scrollIntoView({ behavior: 'smooth' }) }
  function startCheckout() { setCartOpen(false); setCheckoutOpen(true) }

  async function submitOrder(event) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const submit = event.currentTarget.querySelector('button[type="submit"]')
    submit.disabled = true
    try {
      const payload = {
        customerName: form.get('customerName'), email: form.get('email'), phone: form.get('phone'), deliveryAddress: form.get('deliveryAddress'), deliveryNote: form.get('deliveryNote'),
        deliveryDate: `${form.get('deliveryDate')}T${form.get('deliveryTime')}:00`,
        items: cart.map(({ id, quantity }) => ({ productId: id, quantity }))
      }
      const order = await shopApi.createOrder(payload)
      setCart([]); setCheckoutOpen(false); setSuccessOrder(order)
    } catch (e) { setToast(e.message) } finally { submit.disabled = false }
  }

  return <>
    <div className="announcement"><span>Fresh from our kitchen</span><span className="announcement-dot">•</span><span>Free delivery above ₹999</span><span className="announcement-dot">•</span><span>Order by 5 PM for next-day delivery</span></div>
    <header className="header">
      <button className="brand" onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })} aria-label="Crumb and Cream home"><span className="brand-mark">C</span><span><b>CRUMB</b><i>& CREAM</i></span></button>
      <nav><a href="#collection">Our cakes</a><a href="#story">Our story</a><a href="#delivery">Delivery</a></nav>
      <button className="bag-button" onClick={() => setCartOpen(true)} aria-label="Open shopping bag"><Icon name="bag" /><span>Bag</span>{totalItems > 0 && <em>{totalItems}</em>}</button>
    </header>

    <main>
      <section className="hero">
        <div className="hero-copy"><p className="eyebrow"><Icon name="spark" size={15} /> Thoughtfully baked, daily</p><h1>Made for the <em>moments</em><br />you’ll remember.</h1><p className="hero-description">Small-batch cakes with generous layers, honest ingredients, and a little everyday magic.</p><div className="hero-actions"><button className="button button-dark" onClick={jumpToCollection}>Explore the collection <Icon name="arrow" /></button><a href="#story" className="text-link">Meet our bakers <span>↗</span></a></div><div className="hero-notes"><span><b>4.9/5</b> from 2,000+ cake lovers</span><span><b>100%</b> baked to order</span></div></div>
        <div className="hero-art"><div className="hero-blob"></div><img src="https://images.unsplash.com/photo-1578985545062-69928b1d9587?auto=format&fit=crop&w=1200&q=90" alt="Chocolate celebration cake" /><div className="hero-sticker"><span>✦</span><b>Everyday<br />deserves cake</b></div><div className="hero-label"><span>01</span><div><b>Midnight Truffle</b><small>Our all-time favourite</small></div></div></div>
      </section>

      <section className="trust-strip" id="delivery"><div><Icon name="truck" /><span><b>Delivered with care</b><small>Across Bangalore, every day</small></span></div><div><Icon name="leaf" /><span><b>Real ingredients</b><small>No shortcuts, ever</small></span></div><div><Icon name="heart" /><span><b>Made to make you smile</b><small>Gifting made effortless</small></span></div></section>

      <section className="collection" id="collection">
        <div className="section-heading"><div><p className="eyebrow">THE CAKE COUNTER</p><h2>Choose your<br /><em>little joy.</em></h2></div><p>From best-sellers to new favourites,<br />there’s something lovely for every table.</p></div>
        <div className="shop-controls"><label className="search-box"><Icon name="search" size={18} /><input value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Search for a cake..." /></label><select value={sort} onChange={(e) => setSort(e.target.value)} aria-label="Sort cakes"><option value="featured">Sort: Featured</option><option value="price-asc">Price: Low to high</option><option value="price-desc">Price: High to low</option><option value="newest">Newest first</option></select></div>
        <div className="category-row"><button className={!category ? 'active' : ''} onClick={() => setCategory('')}>All cakes <span>{products.length}</span></button>{categories.map((item) => <button key={item.id} className={category === item.slug ? 'active' : ''} onClick={() => setCategory(item.slug)}>{item.name}</button>)}</div>
        {error ? <div className="state-card"><b>We can’t reach the cake counter right now.</b><span>{error} Start the Spring Boot API and refresh.</span></div> : loading ? <div className="product-grid">{[1, 2, 3, 4].map((i) => <div className="skeleton-card" key={i}><i></i><b></b><b></b></div>)}</div> : products.length === 0 ? <div className="state-card"><b>No cakes found.</b><span>Try another flavour or category.</span></div> : <div className="product-grid">{products.map((product) => <ProductCard key={product.id} product={product} onAdd={addToCart} />)}</div>}
      </section>

      <section className="occasion" id="story"><div className="occasion-image"><img src="https://images.unsplash.com/photo-1559622214-f8a9850965bb?auto=format&fit=crop&w=1000&q=85" alt="A cake decorated with flowers" /><div className="scribble">good things<br />take time</div></div><div className="occasion-copy"><p className="eyebrow">OUR KITCHEN PHILOSOPHY</p><h2>Not just a cake.<br />A reason to <em>gather.</em></h2><p>We believe the best celebrations feel personal. That’s why every Crumb & Cream cake is hand-finished in our kitchen, using ingredients we’re proud to name.</p><div className="values"><span><b>01</b><strong>Small batches</strong><small>Baked fresh every morning.</small></span><span><b>02</b><strong>Seasonal flavours</strong><small>Always a little unexpected.</small></span><span><b>03</b><strong>Made by people</strong><small>Never on a production line.</small></span></div></div></section>

      <section className="newsletter"><p className="eyebrow">A NOTE FROM THE KITCHEN</p><h2>Sweet news, delivered.</h2><p>New flavours, cake stories, and a little something special for your birthday.</p><form onSubmit={(e) => { e.preventDefault(); setToast('You’re on the list — welcome to the kitchen!'); e.currentTarget.reset() }}><input type="email" required placeholder="Your email address" aria-label="Email address" /><button className="button button-light">Join us <Icon name="arrow" /></button></form></section>
    </main>
    <footer><span className="footer-brand">CRUMB <i>& CREAM</i></span><span>© 2026 Crumb & Cream</span><span>Freshly baked in Bangalore</span></footer>
    {toast && <div className="toast"><Icon name="check" size={18} />{toast}</div>}
    {cartOpen && <CartDrawer cart={cart} subtotal={subtotal} deliveryFee={deliveryFee} onClose={() => setCartOpen(false)} onChangeQuantity={changeQuantity} onCheckout={startCheckout} />}
    {checkoutOpen && <Checkout cart={cart} subtotal={subtotal} deliveryFee={deliveryFee} onClose={() => setCheckoutOpen(false)} onSubmit={submitOrder} />}
    {successOrder && <Success order={successOrder} onClose={() => setSuccessOrder(null)} />}
  </>
}

function ProductCard({ product, onAdd }) { return <article className="product-card"><div className="product-image"><img src={product.imageUrl} alt={product.name} loading="lazy" />{product.featured && <span className="badge">Best seller</span>}{product.eggless && <span className="eggless"><Icon name="leaf" size={13} /> Eggless</span>}{!product.stock && <span className="sold-out">Sold out</span>}<button className="quick-add" onClick={() => onAdd(product)} disabled={!product.stock} aria-label={`Add ${product.name} to bag`}><Icon name="plus" size={19} /></button></div><div className="product-details"><div><h3>{product.name}</h3><p>{product.flavor} <span>•</span> {product.sizeLabel}</p></div><div className="price">{formatPrice(product.price)} {product.originalPrice && <del>{formatPrice(product.originalPrice)}</del>}</div></div><button className="mobile-add" onClick={() => onAdd(product)} disabled={!product.stock}>{product.stock ? 'Add to bag' : 'Sold out'} <Icon name="plus" size={17} /></button></article> }

function CartDrawer({ cart, subtotal, deliveryFee, onClose, onChangeQuantity, onCheckout }) { return <div className="overlay" role="dialog" aria-modal="true"><div className="drawer"><div className="drawer-head"><div><p className="eyebrow">YOUR ORDER</p><h2>Shopping bag</h2></div><button className="icon-button" onClick={onClose}><Icon name="close" /></button></div>{cart.length === 0 ? <div className="empty-bag"><span>🧁</span><h3>Your bag is waiting.</h3><p>Pick a little joy from the cake counter.</p><button className="button button-dark" onClick={onClose}>Browse cakes</button></div> : <><div className="cart-lines">{cart.map((item) => <div className="cart-line" key={item.id}><img src={item.imageUrl} alt="" /><div className="cart-info"><b>{item.name}</b><small>{item.sizeLabel} · {item.flavor}</small><strong>{formatPrice(item.price * item.quantity)}</strong></div><div className="quantity"><button onClick={() => onChangeQuantity(item.id, -1)} aria-label="Remove one"><Icon name="minus" size={14} /></button><span>{item.quantity}</span><button onClick={() => onChangeQuantity(item.id, 1)} disabled={item.quantity >= item.stock} aria-label="Add one"><Icon name="plus" size={14} /></button></div></div>)}</div><div className="bag-summary"><p><span>Subtotal</span><b>{formatPrice(subtotal)}</b></p><p><span>Delivery</span><b>{deliveryFee ? formatPrice(deliveryFee) : 'Free'}</b></p><p className="bag-total"><span>Total</span><b>{formatPrice(subtotal + deliveryFee)}</b></p><small>{subtotal < 999 ? `Add ${formatPrice(999 - subtotal)} more for free delivery.` : 'You’ve unlocked free delivery!'}</small><button className="button button-dark checkout-button" onClick={onCheckout}>Checkout securely <Icon name="arrow" /></button></div></>}</div></div> }

function Checkout({ cart, subtotal, deliveryFee, onClose, onSubmit }) { return <div className="overlay checkout-overlay" role="dialog" aria-modal="true"><div className="checkout-modal"><div className="modal-head"><div><p className="eyebrow">ALMOST YOURS</p><h2>Delivery details</h2></div><button className="icon-button" onClick={onClose}><Icon name="close" /></button></div><form className="checkout-form" onSubmit={onSubmit}><div className="form-grid"><label>Full name<input name="customerName" required placeholder="Your name" /></label><label>Email address<input name="email" type="email" required placeholder="you@example.com" /></label><label>Phone number<input name="phone" required pattern="[0-9+ -]{8,20}" placeholder="98765 43210" /></label><label>Delivery date<input name="deliveryDate" type="date" min={tomorrow()} required /></label><label>Delivery time<select name="deliveryTime" defaultValue="18:00"><option value="12:00">12:00 PM – 2:00 PM</option><option value="15:00">3:00 PM – 5:00 PM</option><option value="18:00">6:00 PM – 8:00 PM</option></select></label><label className="wide">Delivery address<textarea name="deliveryAddress" required rows="3" placeholder="House / building, street, area, city and PIN code" /></label><label className="wide">Note for the baker <input name="deliveryNote" placeholder="Message on cake or delivery note (optional)" /></label></div><div className="checkout-total"><span>{cart.reduce((n, i) => n + i.quantity, 0)} item{cart.length !== 1 ? 's' : ''}</span><b>{formatPrice(subtotal + deliveryFee)}</b></div><button className="button button-dark place-order" type="submit">Place order <span>·</span> {formatPrice(subtotal + deliveryFee)} <Icon name="arrow" /></button><p className="secure-note">By placing your order, you reserve a fresh baking slot. We’ll confirm your delivery on WhatsApp.</p></form></div></div> }

function Success({ order, onClose }) { return <div className="overlay" role="dialog" aria-modal="true"><div className="success-modal"><div className="success-mark"><Icon name="check" size={34} /></div><p className="eyebrow">ORDER CONFIRMED</p><h2>It’s going to be delicious.</h2><p>Thank you, {order.customerName.split(' ')[0]}! Our kitchen has received your order.</p><div className="order-number"><span>YOUR ORDER NUMBER</span><b>{order.orderNumber}</b></div><p className="success-date">Delivery scheduled for <b>{new Date(order.deliveryDate).toLocaleDateString('en-IN', { weekday: 'long', day: 'numeric', month: 'long' })}</b>.</p><button className="button button-dark" onClick={onClose}>Continue shopping <Icon name="arrow" /></button></div></div> }

export default App

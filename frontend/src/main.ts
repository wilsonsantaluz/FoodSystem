import { Component, HostListener, computed, signal } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { FormsModule } from '@angular/forms';
import { Category, Product, ProductPage, Receipt, graphql, PRODUCT_FIELDS } from './api';
import { cents, brl } from './money';

type Screen = 'products' | 'menu' | 'pos';
type CartItem = { product: Product; quantity: number };
type Editor = { id?: string; code: string; name: string; categoryId: string; unit: string; price: string; active: boolean; visible: boolean; version?: string };

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html'
})
class App {
  screen = signal<Screen>('products');
  categories = signal<Category[]>([]);
  products = signal<Product[]>([]);
  menu = signal<Product[]>([]);
  cart = signal<CartItem[]>([]);
  error = signal('');
  message = signal('');
  busy = signal(false);
  loading = signal(false);
  editor = signal<Editor | null>(null);
  categoryEditor = signal(false);
  categoryName = '';
  search = '';
  productPage = 0;
  totalPages = signal(0);
  categoryFilter = signal('');
  method: 'CASH' | 'PIX' | 'CARD' = 'PIX';
  received = '';
  receipt = signal<Receipt | null>(null);
  pendingRequest: {key: string; fingerprint: string} | null = null;
  money = brl;
  total = computed(() => this.cart().reduce((sum, line) => sum + Number(line.product.priceCents) * line.quantity, 0));
  visibleMenu = computed(() => this.menu().filter(p => !this.categoryFilter() || p.categoryId === this.categoryFilter()));
  constructor() { void this.reload(); }
  async reload() {
    this.loading.set(true);
    this.error.set('');
    try {
      const data = await graphql<{categories: Category[]; products: ProductPage}>(
        'query($search:String,$page:Int!){ categories {id name} products(search:$search,page:$page,size:30){items{'+PRODUCT_FIELDS+'} totalPages totalItems}}',
        {search: this.search, page: this.productPage});
      this.categories.set(data.categories); this.products.set(data.products.items); this.totalPages.set(data.products.totalPages);
      let page = 0; const menu: Product[] = [];
      do {
        const data = await graphql<{menu: ProductPage}>('query($page:Int!){menu(page:$page,size:100){items{'+PRODUCT_FIELDS+'} totalPages totalItems}}', {page});
        menu.push(...data.menu.items);
        page++;
        if (page >= data.menu.totalPages) break;
      } while (true);
      this.menu.set(menu);
      // Keep quantity, refresh availability and prices from server.
      this.cart.update(items => items.flatMap(item => {
        const latest = menu.find(p => p.id === item.product.id);
        return latest ? [{product: latest, quantity: item.quantity}] : [];
      }));
    } catch (error) { this.fail(error); }
    finally { this.loading.set(false); }
  }
  navigate(screen: Screen) { this.screen.set(screen); this.error.set(''); this.message.set(''); this.categoryFilter.set(''); }
  page(delta: number) { this.productPage += delta; void this.reload(); }
  find() { this.productPage = 0; void this.reload(); }
  edit(product?: Product) {
    this.editor.set(product ? {...product, price: (Number(product.priceCents) / 100).toFixed(2).replace('.', ',')} :
      {code:'',name:'',categoryId:this.categories()[0]?.id ?? '',unit:'UN',price:'0,00',active:true,visible:true});
  }
  async save() {
    const form = this.editor(); if (!form || this.busy()) return;
    this.busy.set(true); this.error.set('');
    try {
      const input = {id:form.id,code:form.code,name:form.name,categoryId:form.categoryId,unit:form.unit,priceCents:String(cents(form.price)),active:form.active,visible:form.visible,version:form.version};
      await graphql('mutation($input:ProductInput!){saveProduct(input:$input){id}}',{input});
      this.editor.set(null); this.message.set('Produto salvo.'); await this.reload();
    } catch (e) { this.fail(e); } finally { this.busy.set(false); }
  }
  async createCategory() {
    if (this.busy()) return;
    this.busy.set(true); this.error.set('');
    try {
      await graphql('mutation($name:String!){createCategory(name:$name){id name}}',{name:this.categoryName});
      this.categoryName=''; this.categoryEditor.set(false); await this.reload();
    } catch (e) { this.fail(e); } finally { this.busy.set(false); }
  }
  async toggle(product: Product) {
    if (this.busy()) return;
    this.busy.set(true);
    try {
      await graphql('mutation($id:ID!,$visible:Boolean!,$v:String!){setMenuVisibility(productId:$id,visible:$visible,version:$v){id}}',{id:product.id,visible:!product.visible,v:product.version});
      await this.reload();
    } catch(e) {this.fail(e);} finally {this.busy.set(false);}
  }
  add(product: Product) {
    if (this.busy()) return;
    this.receipt.set(null);
    this.cart.update(items => {
      const existing = items.find(line => line.product.id === product.id);
      return existing ? items.map(line => line === existing ? {...line, quantity:Math.min(999,line.quantity+1)} : line) : [...items,{product,quantity:1}];
    });
  }
  quantity(id: string, delta: number) {
    if (this.busy()) return;
    this.cart.update(items => items.map(line => line.product.id === id ? {...line,quantity:Math.min(999,line.quantity+delta)} : line).filter(line => line.quantity > 0));
  }
  async checkout() {
    if (!this.cart().length || this.busy()) return;
    this.busy.set(true); this.error.set('');
    try {
      const input = {method:this.method, expectedTotalCents:String(this.total()), receivedCents:String(this.method === 'CASH' ? cents(this.received) : this.total()), items:this.cart().map(line=>({productId:line.product.id,quantity:line.quantity}))};
      const fingerprint = JSON.stringify(input);
      if (!this.pendingRequest || this.pendingRequest.fingerprint !== fingerprint) this.pendingRequest={key:crypto.randomUUID(),fingerprint};
      const data=await graphql<{checkout:Receipt}>('mutation($input:CheckoutInput!){checkout(input:$input){id createdAt totalCents receivedCents changeCents method}}',{input:{...input,requestId:this.pendingRequest.key}});
      this.receipt.set(data.checkout); this.cart.set([]); this.received=''; this.pendingRequest=null;
      this.message.set('Venda registrada com sucesso.');
    } catch(e) {this.fail(e);} finally {this.busy.set(false);}
  }
  fail(error: unknown) { this.error.set(error instanceof Error ? error.message : 'Ocorreu um erro.'); }
  @HostListener('document:keydown', ['$event']) keydown(event: KeyboardEvent) {
    if (event.key === 'Escape' && !this.busy()) { this.editor.set(null); this.categoryEditor.set(false); }
    if (event.key === 'F2' && this.screen() === 'products') {event.preventDefault();this.edit();}
    if (event.key === 'F9' && this.screen() === 'pos') {event.preventDefault();void this.checkout();}
  }
}
bootstrapApplication(App).catch(console.error);

import { useEffect, useState } from 'react'
import './App.css'
import { BaseNode, ExpressionNode, LiteralNode } from 'dsl-core'

function App() {
  const [graph, setGraph] = useState<BaseNode | null>(null);

  useEffect(() => {
    fetch('http://localhost:8080/api/graph')
      .then(res => res.json())
      .then(data => setGraph(data as unknown as BaseNode))
      .catch(err => console.error("Failed to fetch graph", err));
  }, []);

  const saveGraph = () => {
    if (!graph) return;
    fetch('http://localhost:8080/api/graph', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(graph)
    })
    .then(res => {
        if (res.ok) alert('Saved successfully!');
        else alert('Failed to save');
    })
    .catch(err => alert('Error saving: ' + err));
  };

  const updateLiteral = (path: number[], newContent: string) => {
    if (!graph) return;
    const newGraph = JSON.parse(JSON.stringify(graph));
    let current: any = newGraph;
    for (const index of path) {
      current = current.children![index];
    }
    if (current.value) {
      current.value.content = newContent;
    }
    setGraph(newGraph);
  };

  const addChild = (path: number[], type: 'literal' | 'expression') => {
    if (!graph) return;
    const newGraph = JSON.parse(JSON.stringify(graph));
    let current: any = newGraph;
    for (const index of path) {
      current = current.children![index];
    }
    
    if (!current.children) current.children = [];
    
    if (type === 'literal') {
      current.children.push({ value: { content: 'New Literal' } });
    } else {
      current.children.push({ children: [] });
    }
    setGraph(newGraph);
  };

  const removeChild = (path: number[]) => {
    if (!graph || path.length === 0) return;
    const newGraph = JSON.parse(JSON.stringify(graph));
    const parentPath = path.slice(0, -1);
    const childIndex = path[path.length - 1];
    
    let current: any = newGraph;
    for (const index of parentPath) {
      current = current.children![index];
    }
    
    if (current.children) {
      current.children.splice(childIndex, 1);
    }
    setGraph(newGraph);
  };

  const renderNode = (node: BaseNode, path: number[] = []) => {
    // Type guards / checks
    const isLiteral = 'value' in (node as any);
    const isExpression = 'children' in (node as any);

    return (
      <div key={path.join('-')} className={`node ${isLiteral ? 'literal-node' : 'expression-node'}`}>
        <div className="node-header">
          <span className="node-type">{isLiteral ? 'Literal' : 'Expression'}</span>
          {path.length > 0 && (
            <button className="delete-btn" onClick={() => removeChild(path)}>×</button>
          )}
        </div>

        {isLiteral && (
          <div className="node-content">
            <input 
              type="text" 
              value={(node as unknown as LiteralNode).value.content} 
              onChange={(e) => updateLiteral(path, e.target.value)}
            />
          </div>
        )}

        {isExpression && (
          <div className="node-children">
            {(node as unknown as ExpressionNode).children.map((child, i) => renderNode(child, [...path, i]))}
            <div className="add-buttons">
              <button onClick={() => addChild(path, 'literal')}>+ Literal</button>
              <button onClick={() => addChild(path, 'expression')}>+ Expression</button>
            </div>
          </div>
        )}
      </div>
    );
  };

  return (
    <div className="app-container">
      <header>
        <h1>BP DSL Editor</h1>
        <button className="save-btn" onClick={saveGraph}>Save Graph</button>
      </header>
      <main>
        {graph ? renderNode(graph) : <p>Loading graph...</p>}
      </main>
    </div>
  )
}

export default App
